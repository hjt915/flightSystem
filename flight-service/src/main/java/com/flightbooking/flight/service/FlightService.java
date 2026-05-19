package com.flightbooking.flight.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.flightbooking.common.dto.FlightQueryDTO;
import com.flightbooking.common.dto.ProvinceDTO;
import com.flightbooking.common.entity.Flight;
import com.flightbooking.common.entity.FlightPrice;
import com.flightbooking.common.exception.BusinessException;
import com.flightbooking.common.result.PageResult;
import com.flightbooking.common.vo.FlightVO;
import com.flightbooking.common.vo.TransferFlightVO;
import com.flightbooking.flight.config.RedisDistributedLock;
import com.flightbooking.flight.mapper.FlightMapper;
import com.flightbooking.flight.mapper.FlightPriceMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 航班服务类
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Slf4j
@Service
public class FlightService extends ServiceImpl<FlightMapper, Flight> {

    @Autowired
    private FlightPriceMapper flightPriceMapper;

    @Autowired
    private RedisDistributedLock redisDistributedLock;
    
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;
    
    // Redis缓存键
    private static final String LOCATIONS_CACHE_KEY = "flight:locations:all";
    private static final String CITIES_BY_PROVINCE_CACHE_KEY = "flight:locations:cities:";
    private static final String AIRPORTS_BY_CITY_CACHE_KEY = "flight:locations:airports:";
    private static final String FLIGHT_QUERY_CACHE_KEY = "flight:query:";
    private static final long CACHE_EXPIRE_HOURS = 24;

    /**
     * 分页查询航班
     * 每一天的航班信息：将数据库中的航班模板动态映射到查询日期
     * 使得用户查询任何一天都能看到当天的航班信息
     * 使用Redis缓存加速查询
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    public PageResult<FlightVO> queryFlightPage(FlightQueryDTO queryDTO) {
        try {
            // 生成缓存键
            String cacheKey = generateFlightQueryCacheKey(queryDTO);
            
            // 尝试从缓存获取
            try {
                Object cachedResult = redisTemplate.opsForValue().get(cacheKey);
                if (cachedResult != null) {
                    log.info("从缓存获取航班查询结果：{}", cacheKey);
                    return (PageResult<FlightVO>) cachedResult;
                }
            } catch (Exception e) {
                log.warn("从缓存获取航班查询失败，将从数据库查询", e);
            }
            
            LocalDate today = LocalDate.now();
            LocalDate maxDate = today.plusMonths(1);
            
            // 确定查询日期
            LocalDate queryDate = queryDTO.getFlightDate() != null ? queryDTO.getFlightDate() : today;
            
            // 检查日期范围
            if (queryDate.isBefore(today)) {
                throw new BusinessException("不能查询今日之前的航班");
            }
            if (queryDate.isAfter(maxDate)) {
                throw new BusinessException("最多只能查询一个月内的航班");
            }

            // 查询所有航班模板（不限制日期，作为基础航班数据）
            LambdaQueryWrapper<Flight> wrapper = new LambdaQueryWrapper<>();

            // 出发省份条件（如果有）
            if (StringUtils.hasText(queryDTO.getDepartureProvince())) {
                // 根据省份获取该省份下的所有城市
                List<String> citiesInProvince = getCitiesByProvinceName(queryDTO.getDepartureProvince());
                if (!citiesInProvince.isEmpty()) {
                    wrapper.in(Flight::getDepartureCity, citiesInProvince);
                } else {
                    // 如果该省份没有城市，返回空结果
                    return PageResult.build(queryDTO.getCurrent(), queryDTO.getSize(), 0L, 0L, Collections.emptyList(), false, false);
                }
            }

            // 出发城市条件
            if (StringUtils.hasText(queryDTO.getDepartureCity())) {
                wrapper.like(Flight::getDepartureCity, queryDTO.getDepartureCity());
            }

            // 到达省份条件（如果有）
            if (StringUtils.hasText(queryDTO.getArrivalProvince())) {
                // 根据省份获取该省份下的所有城市
                List<String> citiesInProvince = getCitiesByProvinceName(queryDTO.getArrivalProvince());
                if (!citiesInProvince.isEmpty()) {
                    wrapper.in(Flight::getArrivalCity, citiesInProvince);
                } else {
                    // 如果该省份没有城市，返回空结果
                    return PageResult.build(queryDTO.getCurrent(), queryDTO.getSize(), 0L, 0L, Collections.emptyList(), false, false);
                }
            }

            // 到达城市条件
            if (StringUtils.hasText(queryDTO.getArrivalCity())) {
                wrapper.like(Flight::getArrivalCity, queryDTO.getArrivalCity());
            }

            // 航空公司条件
            if (StringUtils.hasText(queryDTO.getAirline())) {
                wrapper.like(Flight::getAirline, queryDTO.getAirline());
            }

            // 航班号精确查询条件
            if (StringUtils.hasText(queryDTO.getFlightNo())) {
                wrapper.eq(Flight::getFlightNo, queryDTO.getFlightNo());
            }

            // 只查询正常状态的航班
            wrapper.eq(Flight::getStatus, 1);

            // 按起飞时间排序
            wrapper.orderByAsc(Flight::getDepartureTime);

            // 执行分页查询
            Page<Flight> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
            Page<Flight> resultPage = this.page(page, wrapper);

            // 转换为VO - 将航班日期设置为查询日期，并获取动态价格
            final LocalDate targetDate = queryDate;
            List<FlightVO> voList = resultPage.getRecords().stream()
                    .map(flight -> convertToVOWithTargetDate(flight, targetDate))
                    .collect(Collectors.toList());

            // 价格区间筛选（在VO转换后按经济舱价格过滤）
            if (queryDTO.getMinPrice() != null || queryDTO.getMaxPrice() != null) {
                voList = voList.stream()
                        .filter(vo -> {
                            BigDecimal price = vo.getEconomyPrice();
                            if (price == null) return false;
                            if (queryDTO.getMinPrice() != null && price.compareTo(queryDTO.getMinPrice()) < 0) return false;
                            if (queryDTO.getMaxPrice() != null && price.compareTo(queryDTO.getMaxPrice()) > 0) return false;
                            return true;
                        })
                        .collect(Collectors.toList());
            }

            PageResult<FlightVO> result = PageResult.build(
                    resultPage.getCurrent(),
                    resultPage.getSize(),
                    resultPage.getTotal(),
                    resultPage.getPages(),
                    voList,
                    resultPage.getCurrent() < resultPage.getPages(),
                    resultPage.getCurrent() > 1
            );
            
            // 存入缓存
            try {
                redisTemplate.opsForValue().set(cacheKey, result, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
                log.info("航班查询结果已缓存：{}", cacheKey);
            } catch (Exception e) {
                log.warn("缓存航班查询结果失败", e);
            }
            
            return result;
        } catch (BusinessException e) {
            log.error("航班查询业务异常：", e);
            throw e;
        } catch (Exception e) {
            log.error("航班查询系统异常：", e);
            throw new BusinessException("航班查询失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID查询航班
     *
     * @param id 航班ID
     * @return 航班VO
     */
    public FlightVO getFlightById(Long id) {
        Flight flight = this.getById(id);
        if (flight == null) {
            throw new BusinessException("航班不存在");
        }
        return convertToVO(flight);
    }

    /**
     * 新增航班
     *
     * @param flight 航班信息
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean addFlight(Flight flight) {
        // 初始化剩余座位数
        flight.setEconomyRemain(flight.getEconomySeats());
        flight.setBusinessRemain(flight.getBusinessSeats());
        flight.setFirstRemain(flight.getFirstSeats());
        flight.setStatus(1);
        return this.save(flight);
    }

    /**
     * 更新航班
     *
     * @param flight 航班信息
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean updateFlight(Flight flight) {
        Flight existFlight = this.getById(flight.getId());
        if (existFlight == null) {
            throw new BusinessException("航班不存在");
        }
        return this.updateById(flight);
    }

    /**
     * 删除航班
     *
     * @param id 航班ID
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteFlight(Long id) {
        Flight flight = this.getById(id);
        if (flight == null) {
            throw new BusinessException("航班不存在");
        }
        return this.removeById(id);
    }

    /**
     * 扣减座位库存
     *
     * @param flightId  航班ID
     * @param seatClass 舱位等级
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean deductSeat(Long flightId, String seatClass) {
        int result;
        switch (seatClass.toUpperCase()) {
            case "ECONOMY":
                result = baseMapper.deductEconomySeat(flightId);
                break;
            case "BUSINESS":
                result = baseMapper.deductBusinessSeat(flightId);
                break;
            case "FIRST":
                result = baseMapper.deductFirstSeat(flightId);
                break;
            default:
                throw new BusinessException("无效的舱位等级");
        }
        return result > 0;
    }

    /**
     * 恢复座位库存
     *
     * @param flightId  航班ID
     * @param seatClass 舱位等级
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean restoreSeat(Long flightId, String seatClass) {
        int result;
        switch (seatClass.toUpperCase()) {
            case "ECONOMY":
                result = baseMapper.restoreEconomySeat(flightId);
                break;
            case "BUSINESS":
                result = baseMapper.restoreBusinessSeat(flightId);
                break;
            case "FIRST":
                result = baseMapper.restoreFirstSeat(flightId);
                break;
            default:
                throw new BusinessException("无效的舱位等级");
        }
        return result > 0;
    }

    /**
     * 锁定座位（使用分布式锁保证并发安全）
     * 通过分布式锁确保同一航班同一舱位的锁定操作排队执行
     * 防止高并发场景下的超卖问题
     *
     * @param flightId  航班ID
     * @param seatClass 舱位等级
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean lockSeat(Long flightId, String seatClass) {
        // 生成分布式锁的键名
        String lockKey = RedisDistributedLock.generateSeatLockKey(flightId, seatClass);
        // 生成唯一请求ID，用于释放锁时验证
        String requestId = UUID.randomUUID().toString();
        
        // 尝试获取分布式锁，超时时间10秒
        boolean locked = redisDistributedLock.tryLock(lockKey, requestId, 10, TimeUnit.SECONDS);
        if (!locked) {
            log.warn("获取座位锁失败，可能存在并发操作：flightId={}, seatClass={}", flightId, seatClass);
            throw new BusinessException("系统繁忙，请稍后重试");
        }
        
        try {
            // 获取锁成功，执行座位锁定操作
            int result;
            switch (seatClass.toUpperCase()) {
                case "ECONOMY":
                    result = baseMapper.lockEconomySeat(flightId);
                    break;
                case "BUSINESS":
                    result = baseMapper.lockBusinessSeat(flightId);
                    break;
                case "FIRST":
                    result = baseMapper.lockFirstSeat(flightId);
                    break;
                default:
                    throw new BusinessException("无效的舱位等级");
            }
            
            if (result > 0) {
                log.info("座位锁定成功：flightId={}, seatClass={}", flightId, seatClass);
            } else {
                log.warn("座位锁定失败（座位不足）：flightId={}, seatClass={}", flightId, seatClass);
            }
            
            return result > 0;
        } finally {
            // 无论成功还是失败，都要释放分布式锁
            redisDistributedLock.releaseLock(lockKey, requestId);
        }
    }

    /**
     * 解锁座位（使用分布式锁保证并发安全）
     * 通过分布式锁确保同一航班同一舱位的解锁操作排队执行
     *
     * @param flightId  航班ID
     * @param seatClass 舱位等级
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean unlockSeat(Long flightId, String seatClass) {
        // 生成分布式锁的键名
        String lockKey = RedisDistributedLock.generateSeatLockKey(flightId, seatClass);
        // 生成唯一请求ID
        String requestId = UUID.randomUUID().toString();
        
        // 尝试获取分布式锁，超时时间10秒
        boolean locked = redisDistributedLock.tryLock(lockKey, requestId, 10, TimeUnit.SECONDS);
        if (!locked) {
            log.warn("获取座位锁失败：flightId={}, seatClass={}", flightId, seatClass);
            throw new BusinessException("系统繁忙，请稍后重试");
        }
        
        try {
            // 获取锁成功，执行座位解锁操作
            int result;
            switch (seatClass.toUpperCase()) {
                case "ECONOMY":
                    result = baseMapper.unlockEconomySeat(flightId);
                    break;
                case "BUSINESS":
                    result = baseMapper.unlockBusinessSeat(flightId);
                    break;
                case "FIRST":
                    result = baseMapper.unlockFirstSeat(flightId);
                    break;
                default:
                    throw new BusinessException("无效的舱位等级");
            }
            
            if (result > 0) {
                log.info("座位解锁成功：flightId={}, seatClass={}", flightId, seatClass);
            } else {
                log.warn("座位解锁失败：flightId={}, seatClass={}", flightId, seatClass);
            }
            
            return result > 0;
        } finally {
            // 无论成功还是失败，都要释放分布式锁
            redisDistributedLock.releaseLock(lockKey, requestId);
        }
    }

    /**
     * 转换为VO
     *
     * @param flight 航班实体
     * @return 航班VO
     */
    private FlightVO convertToVO(Flight flight) {
        FlightVO vo = new FlightVO();
        BeanUtils.copyProperties(flight, vo);
        // 设置状态描述
        if (flight.getStatus() != null) {
            switch (flight.getStatus()) {
                case 0:
                    vo.setStatusDesc("已取消");
                    break;
                case 1:
                    vo.setStatusDesc("正常");
                    break;
                case 2:
                    vo.setStatusDesc("延误");
                    break;
                default:
                    vo.setStatusDesc("未知");
            }
        }
        return vo;
    }

    /**
     * 转换为VO并获取动态价格
     * 从flight_price表中获取指定日期的动态价格
     *
     * @param flight 航班实体
     * @return 航班VO（包含动态价格）
     */
    private FlightVO convertToVOWithPrice(Flight flight) {
        FlightVO vo = convertToVO(flight);
        
        // 获取基础价格
        BigDecimal basePrice = flight.getBasePrice() != null ? flight.getBasePrice() : BigDecimal.ZERO;
        
        // 设置基础价格到VO
        vo.setBasePrice(basePrice);
        
        // 查询该航班当日的动态价格
        if (flight.getFlightDate() != null) {
            LambdaQueryWrapper<FlightPrice> priceWrapper = new LambdaQueryWrapper<>();
            priceWrapper.eq(FlightPrice::getFlightId, flight.getId())
                       .eq(FlightPrice::getEffectiveDate, flight.getFlightDate());
            FlightPrice price = flightPriceMapper.selectOne(priceWrapper);
            
            if (price != null) {
                // 使用动态价格（考虑折扣）
                // 经济舱价格 = 基础价格 * 经济舱折扣
                BigDecimal economyDiscount = price.getEconomyDiscount() != null ? price.getEconomyDiscount() : BigDecimal.ONE;
                BigDecimal businessDiscount = price.getBusinessDiscount() != null ? price.getBusinessDiscount() : new BigDecimal("2.0");
                BigDecimal firstDiscount = price.getFirstDiscount() != null ? price.getFirstDiscount() : new BigDecimal("4.0");
                
                vo.setEconomyPrice(basePrice.multiply(economyDiscount).setScale(2, BigDecimal.ROUND_HALF_UP));
                vo.setBusinessPrice(basePrice.multiply(businessDiscount).setScale(2, BigDecimal.ROUND_HALF_UP));
                vo.setFirstPrice(basePrice.multiply(firstDiscount).setScale(2, BigDecimal.ROUND_HALF_UP));
            } else {
                // 没有动态价格，使用默认价格
                vo.setEconomyPrice(basePrice);
                vo.setBusinessPrice(basePrice.multiply(new BigDecimal("2.0")).setScale(2, BigDecimal.ROUND_HALF_UP));
                vo.setFirstPrice(basePrice.multiply(new BigDecimal("4.0")).setScale(2, BigDecimal.ROUND_HALF_UP));
            }
        } else {
            // 没有日期信息，使用默认价格
            vo.setEconomyPrice(basePrice);
            vo.setBusinessPrice(basePrice.multiply(new BigDecimal("2.0")).setScale(2, BigDecimal.ROUND_HALF_UP));
            vo.setFirstPrice(basePrice.multiply(new BigDecimal("4.0")).setScale(2, BigDecimal.ROUND_HALF_UP));
        }
        
        return vo;
    }
    
    /**
     * 转换为VO并应用目标日期
     * 将数据库中的航班模板映射到指定的查询日期
     *
     * @param flight 航班实体
     * @param targetDate 目标查询日期
     * @return 航班VO（包含目标日期和动态价格）
     */
    private FlightVO convertToVOWithTargetDate(Flight flight, LocalDate targetDate) {
        FlightVO vo = convertToVO(flight);
        
        // 设置目标日期为查询日期
        vo.setFlightDate(targetDate);
        
        // 获取基础价格
        BigDecimal basePrice = flight.getBasePrice() != null ? flight.getBasePrice() : BigDecimal.ZERO;
        
        // 设置基础价格到VO
        vo.setBasePrice(basePrice);
        
        // 查询该航班在目标日期的动态价格
        LambdaQueryWrapper<FlightPrice> priceWrapper = new LambdaQueryWrapper<>();
        priceWrapper.eq(FlightPrice::getFlightId, flight.getId())
                   .eq(FlightPrice::getEffectiveDate, targetDate);
        FlightPrice price = flightPriceMapper.selectOne(priceWrapper);
        
        if (price != null) {
            // 使用动态价格（考虑折扣）
            BigDecimal economyDiscount = price.getEconomyDiscount() != null ? price.getEconomyDiscount() : BigDecimal.ONE;
            BigDecimal businessDiscount = price.getBusinessDiscount() != null ? price.getBusinessDiscount() : new BigDecimal("2.0");
            BigDecimal firstDiscount = price.getFirstDiscount() != null ? price.getFirstDiscount() : new BigDecimal("4.0");
            
            vo.setEconomyPrice(basePrice.multiply(economyDiscount).setScale(2, BigDecimal.ROUND_HALF_UP));
            vo.setBusinessPrice(basePrice.multiply(businessDiscount).setScale(2, BigDecimal.ROUND_HALF_UP));
            vo.setFirstPrice(basePrice.multiply(firstDiscount).setScale(2, BigDecimal.ROUND_HALF_UP));
        } else {
            // 没有动态价格，使用默认价格
            vo.setEconomyPrice(basePrice);
            vo.setBusinessPrice(basePrice.multiply(new BigDecimal("2.0")).setScale(2, BigDecimal.ROUND_HALF_UP));
            vo.setFirstPrice(basePrice.multiply(new BigDecimal("4.0")).setScale(2, BigDecimal.ROUND_HALF_UP));
        }
        
        return vo;
    }
    
    /**
     * 获取所有省份、城市、机场（级联数据）
     * 使用Redis缓存
     *
     * @return 省份-城市-机场级联数据
     */
    public List<ProvinceDTO> getAllLocations() {
        // 尝试从缓存获取
        try {
            Object cachedResult = redisTemplate.opsForValue().get(LOCATIONS_CACHE_KEY);
            if (cachedResult != null) {
                log.info("从缓存获取所有位置数据");
                return (List<ProvinceDTO>) cachedResult;
            }
        } catch (Exception e) {
            log.warn("从缓存获取位置数据失败，将重新构建", e);
        }
        
        // 构建位置数据
        List<ProvinceDTO> locations = buildLocationData();
        
        // 存入缓存
        try {
            redisTemplate.opsForValue().set(LOCATIONS_CACHE_KEY, locations, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
            log.info("所有位置数据已缓存");
        } catch (Exception e) {
            log.warn("缓存位置数据失败", e);
        }
        
        return locations;
    }
    
    /**
     * 根据省份获取城市列表
     * 使用Redis缓存
     *
     * @param province 省份名称
     * @return 城市列表
     */
    public List<ProvinceDTO.CityDTO> getCitiesByProvince(String province) {
        String cacheKey = CITIES_BY_PROVINCE_CACHE_KEY + province;
        
        // 尝试从缓存获取
        try {
            Object cachedResult = redisTemplate.opsForValue().get(cacheKey);
            if (cachedResult != null) {
                log.info("从缓存获取{}的城市列表", province);
                return (List<ProvinceDTO.CityDTO>) cachedResult;
            }
        } catch (Exception e) {
            log.warn("从缓存获取城市列表失败，将重新构建", e);
        }
        
        // 构建城市数据
        List<ProvinceDTO.CityDTO> cities = buildCitiesByProvince(province);
        
        // 存入缓存
        try {
            redisTemplate.opsForValue().set(cacheKey, cities, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
            log.info("{}的城市列表已缓存", province);
        } catch (Exception e) {
            log.warn("缓存城市列表失败", e);
        }
        
        return cities;
    }
    
    /**
     * 根据城市获取机场列表
     * 使用Redis缓存
     *
     * @param city 城市名称
     * @return 机场列表
     */
    public List<ProvinceDTO.CityDTO.AirportDTO> getAirportsByCity(String city) {
        String cacheKey = AIRPORTS_BY_CITY_CACHE_KEY + city;
        
        // 尝试从缓存获取
        try {
            Object cachedResult = redisTemplate.opsForValue().get(cacheKey);
            if (cachedResult != null) {
                log.info("从缓存获取{}的机场列表", city);
                return (List<ProvinceDTO.CityDTO.AirportDTO>) cachedResult;
            }
        } catch (Exception e) {
            log.warn("从缓存获取机场列表失败，将重新构建", e);
        }
        
        // 构建机场数据
        List<ProvinceDTO.CityDTO.AirportDTO> airports = buildAirportsByCity(city);
        
        // 存入缓存
        try {
            redisTemplate.opsForValue().set(cacheKey, airports, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
            log.info("{}的机场列表已缓存", city);
        } catch (Exception e) {
            log.warn("缓存机场列表失败", e);
        }
        
        return airports;
    }
    
    /**
     * 根据省份名称获取该省份下的所有城市名称
     *
     * @param province 省份名称
     * @return 城市名称列表
     */
    private List<String> getCitiesByProvinceName(String province) {
        List<ProvinceDTO.CityDTO> cities = getCitiesByProvince(province);
        return cities.stream()
                .map(ProvinceDTO.CityDTO::getCityName)
                .collect(Collectors.toList());
    }
    
    /**
     * 生成航班查询缓存键
     *
     * @param queryDTO 查询条件
     * @return 缓存键
     */
    private String generateFlightQueryCacheKey(FlightQueryDTO queryDTO) {
        StringBuilder keyBuilder = new StringBuilder(FLIGHT_QUERY_CACHE_KEY);
        keyBuilder.append(queryDTO.getDepartureProvince()).append("_");
        keyBuilder.append(queryDTO.getDepartureCity()).append("_");
        keyBuilder.append(queryDTO.getArrivalProvince()).append("_");
        keyBuilder.append(queryDTO.getArrivalCity()).append("_");
        keyBuilder.append(queryDTO.getFlightDate()).append("_");
        keyBuilder.append(queryDTO.getAirline()).append("_");
        keyBuilder.append(queryDTO.getFlightNo()).append("_");
        keyBuilder.append(queryDTO.getMinPrice()).append("_");
        keyBuilder.append(queryDTO.getMaxPrice()).append("_");
        keyBuilder.append(queryDTO.getCurrent()).append("_");
        keyBuilder.append(queryDTO.getSize());
        return keyBuilder.toString();
    }
    
    /**
     * 构建位置数据
     * 包含中国全国34个省级行政区（23个省、5个自治区、4个直辖市、2个特别行政区）
     * 主要城市及其机场信息
     *
     * @return 省份-城市-机场级联数据
     */
    private List<ProvinceDTO> buildLocationData() {
        List<ProvinceDTO> provinces = new ArrayList<>();
        
        // ==================== 4个直辖市 ====================
        // 北京市
        List<ProvinceDTO.CityDTO.AirportDTO> beijingAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("首都国际机场", "PEK"),
                new ProvinceDTO.CityDTO.AirportDTO("大兴国际机场", "PKX")
        );
        provinces.add(new ProvinceDTO("北京", Arrays.asList(
                new ProvinceDTO.CityDTO("北京", beijingAirports)
        )));
        
        // 上海市
        List<ProvinceDTO.CityDTO.AirportDTO> shanghaiAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("浦东国际机场", "PVG"),
                new ProvinceDTO.CityDTO.AirportDTO("虹桥国际机场", "SHA")
        );
        provinces.add(new ProvinceDTO("上海", Arrays.asList(
                new ProvinceDTO.CityDTO("上海", shanghaiAirports)
        )));
        
        // 天津市
        List<ProvinceDTO.CityDTO.AirportDTO> tianjinAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("滨海国际机场", "TSN")
        );
        provinces.add(new ProvinceDTO("天津", Arrays.asList(
                new ProvinceDTO.CityDTO("天津", tianjinAirports)
        )));
        
        // 重庆市
        List<ProvinceDTO.CityDTO.AirportDTO> chongqingAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("江北国际机场", "CKG")
        );
        provinces.add(new ProvinceDTO("重庆", Arrays.asList(
                new ProvinceDTO.CityDTO("重庆", chongqingAirports)
        )));
        
        // ==================== 23个省 ====================
        // 河北省
        List<ProvinceDTO.CityDTO.AirportDTO> shijiazhuangAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("正定国际机场", "SJW")
        );
        provinces.add(new ProvinceDTO("河北", Arrays.asList(
                new ProvinceDTO.CityDTO("石家庄", shijiazhuangAirports)
        )));
        
        // 山西省
        List<ProvinceDTO.CityDTO.AirportDTO> taiyuanAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("武宿国际机场", "TYN")
        );
        provinces.add(new ProvinceDTO("山西", Arrays.asList(
                new ProvinceDTO.CityDTO("太原", taiyuanAirports)
        )));
        
        // 辽宁省
        List<ProvinceDTO.CityDTO.AirportDTO> shenyangAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("桃仙国际机场", "SHE")
        );
        List<ProvinceDTO.CityDTO.AirportDTO> dalianAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("周水子国际机场", "DLC")
        );
        provinces.add(new ProvinceDTO("辽宁", Arrays.asList(
                new ProvinceDTO.CityDTO("沈阳", shenyangAirports),
                new ProvinceDTO.CityDTO("大连", dalianAirports)
        )));
        
        // 吉林省
        List<ProvinceDTO.CityDTO.AirportDTO> changchunAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("龙嘉国际机场", "CGQ")
        );
        provinces.add(new ProvinceDTO("吉林", Arrays.asList(
                new ProvinceDTO.CityDTO("长春", changchunAirports)
        )));
        
        // 黑龙江省
        List<ProvinceDTO.CityDTO.AirportDTO> harbinAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("太平国际机场", "HRB")
        );
        provinces.add(new ProvinceDTO("黑龙江", Arrays.asList(
                new ProvinceDTO.CityDTO("哈尔滨", harbinAirports)
        )));
        
        // 江苏省
        List<ProvinceDTO.CityDTO.AirportDTO> nanjingAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("禄口国际机场", "NKG")
        );
        List<ProvinceDTO.CityDTO.AirportDTO> suzhouAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("苏南硕放国际机场", "WUX")
        );
        provinces.add(new ProvinceDTO("江苏", Arrays.asList(
                new ProvinceDTO.CityDTO("南京", nanjingAirports),
                new ProvinceDTO.CityDTO("苏州", suzhouAirports)
        )));
        
        // 浙江省
        List<ProvinceDTO.CityDTO.AirportDTO> hangzhouAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("萧山国际机场", "HGH")
        );
        List<ProvinceDTO.CityDTO.AirportDTO> ningboAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("栎社国际机场", "NGB")
        );
        provinces.add(new ProvinceDTO("浙江", Arrays.asList(
                new ProvinceDTO.CityDTO("杭州", hangzhouAirports),
                new ProvinceDTO.CityDTO("宁波", ningboAirports)
        )));
        
        // 安徽省
        List<ProvinceDTO.CityDTO.AirportDTO> hefeiAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("新桥国际机场", "HFE")
        );
        provinces.add(new ProvinceDTO("安徽", Arrays.asList(
                new ProvinceDTO.CityDTO("合肥", hefeiAirports)
        )));
        
        // 福建省
        List<ProvinceDTO.CityDTO.AirportDTO> xiamenAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("高崎国际机场", "XMN")
        );
        List<ProvinceDTO.CityDTO.AirportDTO> fuzhouAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("长乐国际机场", "FOC")
        );
        provinces.add(new ProvinceDTO("福建", Arrays.asList(
                new ProvinceDTO.CityDTO("福州", fuzhouAirports),
                new ProvinceDTO.CityDTO("厦门", xiamenAirports)
        )));
        
        // 江西省
        List<ProvinceDTO.CityDTO.AirportDTO> nanchangAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("昌北国际机场", "KHN")
        );
        provinces.add(new ProvinceDTO("江西", Arrays.asList(
                new ProvinceDTO.CityDTO("南昌", nanchangAirports)
        )));
        
        // 山东省
        List<ProvinceDTO.CityDTO.AirportDTO> qingdaoAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("胶东国际机场", "TAO")
        );
        List<ProvinceDTO.CityDTO.AirportDTO> jinanAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("遥墙国际机场", "TNA")
        );
        provinces.add(new ProvinceDTO("山东", Arrays.asList(
                new ProvinceDTO.CityDTO("济南", jinanAirports),
                new ProvinceDTO.CityDTO("青岛", qingdaoAirports)
        )));
        
        // 河南省
        List<ProvinceDTO.CityDTO.AirportDTO> zhengzhouAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("新郑国际机场", "CGO")
        );
        provinces.add(new ProvinceDTO("河南", Arrays.asList(
                new ProvinceDTO.CityDTO("郑州", zhengzhouAirports)
        )));
        
        // 湖北省
        List<ProvinceDTO.CityDTO.AirportDTO> wuhanAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("天河国际机场", "WUH")
        );
        provinces.add(new ProvinceDTO("湖北", Arrays.asList(
                new ProvinceDTO.CityDTO("武汉", wuhanAirports)
        )));
        
        // 湖南省
        List<ProvinceDTO.CityDTO.AirportDTO> changshaAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("黄花国际机场", "CSX")
        );
        provinces.add(new ProvinceDTO("湖南", Arrays.asList(
                new ProvinceDTO.CityDTO("长沙", changshaAirports)
        )));
        
        // 广东省
        List<ProvinceDTO.CityDTO.AirportDTO> guangzhouAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("白云国际机场", "CAN")
        );
        List<ProvinceDTO.CityDTO.AirportDTO> shenzhenAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("宝安国际机场", "SZX")
        );
        List<ProvinceDTO.CityDTO.AirportDTO> zhuhaiAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("金湾机场", "ZUH")
        );
        provinces.add(new ProvinceDTO("广东", Arrays.asList(
                new ProvinceDTO.CityDTO("广州", guangzhouAirports),
                new ProvinceDTO.CityDTO("深圳", shenzhenAirports),
                new ProvinceDTO.CityDTO("珠海", zhuhaiAirports)
        )));
        
        // 海南省
        List<ProvinceDTO.CityDTO.AirportDTO> haikouAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("美兰国际机场", "HAK")
        );
        List<ProvinceDTO.CityDTO.AirportDTO> sanyaAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("凤凰国际机场", "SYX")
        );
        provinces.add(new ProvinceDTO("海南", Arrays.asList(
                new ProvinceDTO.CityDTO("海口", haikouAirports),
                new ProvinceDTO.CityDTO("三亚", sanyaAirports)
        )));
        
        // 四川省
        List<ProvinceDTO.CityDTO.AirportDTO> chengduAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("双流国际机场", "CTU"),
                new ProvinceDTO.CityDTO.AirportDTO("天府国际机场", "TFU")
        );
        provinces.add(new ProvinceDTO("四川", Arrays.asList(
                new ProvinceDTO.CityDTO("成都", chengduAirports)
        )));
        
        // 贵州省
        List<ProvinceDTO.CityDTO.AirportDTO> guiyangAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("龙洞堡国际机场", "KWE")
        );
        provinces.add(new ProvinceDTO("贵州", Arrays.asList(
                new ProvinceDTO.CityDTO("贵阳", guiyangAirports)
        )));
        
        // 云南省
        List<ProvinceDTO.CityDTO.AirportDTO> kunmingAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("长水国际机场", "KMG")
        );
        provinces.add(new ProvinceDTO("云南", Arrays.asList(
                new ProvinceDTO.CityDTO("昆明", kunmingAirports)
        )));
        
        // 陕西省
        List<ProvinceDTO.CityDTO.AirportDTO> xianAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("咸阳国际机场", "XIY")
        );
        provinces.add(new ProvinceDTO("陕西", Arrays.asList(
                new ProvinceDTO.CityDTO("西安", xianAirports)
        )));
        
        // 甘肃省
        List<ProvinceDTO.CityDTO.AirportDTO> lanzhouAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("中川国际机场", "LHW")
        );
        provinces.add(new ProvinceDTO("甘肃", Arrays.asList(
                new ProvinceDTO.CityDTO("兰州", lanzhouAirports)
        )));
        
        // 青海省
        List<ProvinceDTO.CityDTO.AirportDTO> xiningAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("曹家堡国际机场", "XNN")
        );
        provinces.add(new ProvinceDTO("青海", Arrays.asList(
                new ProvinceDTO.CityDTO("西宁", xiningAirports)
        )));
        
        // 台湾省
        List<ProvinceDTO.CityDTO.AirportDTO> taipeiAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("桃园国际机场", "TPE"),
                new ProvinceDTO.CityDTO.AirportDTO("松山机场", "TSA")
        );
        provinces.add(new ProvinceDTO("台湾", Arrays.asList(
                new ProvinceDTO.CityDTO("台北", taipeiAirports)
        )));
        
        // ==================== 5个自治区 ====================
        // 内蒙古自治区
        List<ProvinceDTO.CityDTO.AirportDTO> huhehaoteAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("白塔国际机场", "HET")
        );
        provinces.add(new ProvinceDTO("内蒙古", Arrays.asList(
                new ProvinceDTO.CityDTO("呼和浩特", huhehaoteAirports)
        )));
        
        // 广西壮族自治区
        List<ProvinceDTO.CityDTO.AirportDTO> nanningAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("吴圩国际机场", "NNG")
        );
        List<ProvinceDTO.CityDTO.AirportDTO> guilinAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("两江国际机场", "KWL")
        );
        provinces.add(new ProvinceDTO("广西", Arrays.asList(
                new ProvinceDTO.CityDTO("南宁", nanningAirports),
                new ProvinceDTO.CityDTO("桂林", guilinAirports)
        )));
        
        // 西藏自治区
        List<ProvinceDTO.CityDTO.AirportDTO> lasaAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("贡嘎国际机场", "LXA")
        );
        provinces.add(new ProvinceDTO("西藏", Arrays.asList(
                new ProvinceDTO.CityDTO("拉萨", lasaAirports)
        )));
        
        // 宁夏回族自治区
        List<ProvinceDTO.CityDTO.AirportDTO> yinchuanAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("河东国际机场", "INC")
        );
        provinces.add(new ProvinceDTO("宁夏", Arrays.asList(
                new ProvinceDTO.CityDTO("银川", yinchuanAirports)
        )));
        
        // 新疆维吾尔自治区
        List<ProvinceDTO.CityDTO.AirportDTO> wulumuqiAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("地窝堡国际机场", "URC")
        );
        provinces.add(new ProvinceDTO("新疆", Arrays.asList(
                new ProvinceDTO.CityDTO("乌鲁木齐", wulumuqiAirports)
        )));
        
        // ==================== 2个特别行政区 ====================
        // 香港特别行政区
        List<ProvinceDTO.CityDTO.AirportDTO> xianggangAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("香港国际机场", "HKG")
        );
        provinces.add(new ProvinceDTO("香港", Arrays.asList(
                new ProvinceDTO.CityDTO("香港", xianggangAirports)
        )));
        
        // 澳门特别行政区
        List<ProvinceDTO.CityDTO.AirportDTO> aomenAirports = Arrays.asList(
                new ProvinceDTO.CityDTO.AirportDTO("澳门国际机场", "MFM")
        );
        provinces.add(new ProvinceDTO("澳门", Arrays.asList(
                new ProvinceDTO.CityDTO("澳门", aomenAirports)
        )));
        
        return provinces;
    }
    
    /**
     * 根据省份构建城市列表
     *
     * @param province 省份名称
     * @return 城市列表
     */
    private List<ProvinceDTO.CityDTO> buildCitiesByProvince(String province) {
        List<ProvinceDTO> allLocations = buildLocationData();
        return allLocations.stream()
                .filter(p -> p.getProvinceName().equals(province))
                .flatMap(p -> p.getCities().stream())
                .collect(Collectors.toList());
    }
    
    /**
     * 根据城市构建机场列表
     *
     * @param city 城市名称
     * @return 机场列表
     */
    private List<ProvinceDTO.CityDTO.AirportDTO> buildAirportsByCity(String city) {
        List<ProvinceDTO> allLocations = buildLocationData();
        return allLocations.stream()
                .flatMap(p -> p.getCities().stream())
                .filter(c -> c.getCityName().equals(city))
                .flatMap(c -> c.getAirports().stream())
                .collect(Collectors.toList());
    }
    
    /**
     * 智能推荐中转航班
     * 当没有直飞航班时，推荐中转方案
     *
     * @param departureCity 出发城市
     * @param arrivalCity 到达城市
     * @param flightDate 航班日期
     * @return 中转航班列表
     */
    public List<TransferFlightVO> findTransferFlights(String departureCity, String arrivalCity, LocalDate flightDate) {
        log.info("查询中转航班：{} -> {}, 日期：{}", departureCity, arrivalCity, flightDate);
        
        List<TransferFlightVO> transferFlights = new ArrayList<>();
        
        try {
            // 获取所有城市列表作为潜在的中转城市
            List<ProvinceDTO> allLocations = getAllLocations();
            List<String> allCities = allLocations.stream()
                    .flatMap(p -> p.getCities().stream())
                    .map(ProvinceDTO.CityDTO::getCityName)
                    .distinct()
                    .collect(Collectors.toList());
            
            // 遍历所有可能的中转城市
            for (String transferCity : allCities) {
                // 跳过出发城市和到达城市
                if (transferCity.equals(departureCity) || transferCity.equals(arrivalCity)) {
                    continue;
                }
                
                // 查询第一段航班：出发城市 -> 中转城市
                // 中转算法使用 queryRouteFlights（仅按航线匹配，不限日期），
                // 否则数据库日期稀疏会导致几乎无法撮合
                List<FlightVO> firstLegFlights = queryRouteFlights(departureCity, transferCity, flightDate);
                
                if (firstLegFlights.isEmpty()) {
                    continue;
                }
                
                // 查询第二段航班：中转城市 -> 到达城市
                List<FlightVO> secondLegFlights = queryRouteFlights(transferCity, arrivalCity, flightDate);
                
                if (secondLegFlights.isEmpty()) {
                    continue;
                }
                
                // 组合两段航班，生成中转方案
                for (FlightVO firstFlight : firstLegFlights) {
                    for (FlightVO secondFlight : secondLegFlights) {
                        // 计算中转时间（分钟）
                        int transferTime = calculateTransferTime(firstFlight, secondFlight);
                        
                        // 中转时间必须在60分钟到480分钟（8小时）之间
                        if (transferTime < 60 || transferTime > 480) {
                            continue;
                        }
                        
                        // 创建中转航班方案
                        TransferFlightVO transferFlight = buildTransferFlightVO(
                                firstFlight, secondFlight, transferCity, transferTime);
                        transferFlights.add(transferFlight);
                    }
                }
            }
            
            // 按推荐指数和总价格排序
            transferFlights.sort((a, b) -> {
                // 首先按推荐指数降序
                int recommendCompare = b.getRecommendLevel().compareTo(a.getRecommendLevel());
                if (recommendCompare != 0) {
                    return recommendCompare;
                }
                // 然后按总价格升序
                return a.getTotalEconomyPrice().compareTo(b.getTotalEconomyPrice());
            });
            
            // 限制返回数量（最多20个方案）
            if (transferFlights.size() > 20) {
                transferFlights = transferFlights.subList(0, 20);
            }
            
            log.info("找到 {} 个中转航班方案", transferFlights.size());
            
        } catch (Exception e) {
            log.error("查询中转航班异常", e);
        }
        
        return transferFlights;
    }
    
    /**
     * 往返航班查询
     * 查询去程和回程航班，返回两组结果
     *
     * @param departureCity 出发城市
     * @param arrivalCity 到达城市
     * @param goDate 去程日期
     * @param returnDate 返程日期
     * @return 包含去程和回程航班的Map
     */
    public Map<String, Object> queryRoundTripFlights(String departureCity, String arrivalCity,
                                                      LocalDate goDate, LocalDate returnDate) {
        log.info("查询往返航班：{} -> {}, 去程日期：{}, 返程日期：{}", departureCity, arrivalCity, goDate, returnDate);

        LocalDate today = LocalDate.now();
        if (goDate.isBefore(today)) {
            throw new BusinessException("去程日期不能早于今天");
        }
        if (returnDate.isBefore(goDate)) {
            throw new BusinessException("返程日期不能早于去程日期");
        }
        if (returnDate.isAfter(today.plusMonths(1))) {
            throw new BusinessException("最多只能查询一个月内的航班");
        }

        // 查询去程航班
        List<FlightVO> goFlights = queryDirectFlights(departureCity, arrivalCity, goDate);
        // 价格区间筛选
        goFlights = filterByPriceRange(goFlights, null, null);

        // 查询回程航班（出发和到达互换）
        List<FlightVO> returnFlights = queryDirectFlights(arrivalCity, departureCity, returnDate);
        returnFlights = filterByPriceRange(returnFlights, null, null);

        Map<String, Object> result = new HashMap<>();
        result.put("goFlights", goFlights);
        result.put("returnFlights", returnFlights);
        result.put("goDate", goDate);
        result.put("returnDate", returnDate);
        result.put("departureCity", departureCity);
        result.put("arrivalCity", arrivalCity);

        return result;
    }

    /**
     * 按价格区间过滤航班列表
     *
     * @param flights 航班列表
     * @param minPrice 最低价格
     * @param maxPrice 最高价格
     * @return 过滤后的航班列表
     */
    private List<FlightVO> filterByPriceRange(List<FlightVO> flights, BigDecimal minPrice, BigDecimal maxPrice) {
        if (minPrice == null && maxPrice == null) {
            return flights;
        }
        return flights.stream()
                .filter(vo -> {
                    BigDecimal price = vo.getEconomyPrice();
                    if (price == null) return false;
                    if (minPrice != null && price.compareTo(minPrice) < 0) return false;
                    if (maxPrice != null && price.compareTo(maxPrice) > 0) return false;
                    return true;
                })
                .collect(Collectors.toList());
    }

    /**
     * 查询直飞航班
     * 注意：必须按 flight_date 精确匹配，否则会把其他日期的航班误当成同一天的中转/往返候选。
     *
     * @param departureCity 出发城市
     * @param arrivalCity 到达城市
     * @param flightDate 航班日期
     * @return 直飞航班列表
     */
    private List<FlightVO> queryDirectFlights(String departureCity, String arrivalCity, LocalDate flightDate) {
        LambdaQueryWrapper<Flight> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(Flight::getDepartureCity, departureCity)
               .like(Flight::getArrivalCity, arrivalCity)
               .eq(Flight::getFlightDate, flightDate)
               .eq(Flight::getStatus, 1)
               .orderByAsc(Flight::getDepartureTime);

        List<Flight> flights = this.list(wrapper);

        return flights.stream()
                .map(flight -> convertToVOWithTargetDate(flight, flightDate))
                .collect(Collectors.toList());
    }

    /**
     * 查询某条航线下的全部可用航班（仅按出发城市、到达城市、状态过滤，不限 flight_date）。
     * 专用于中转算法：当前数据库每对城市的航班日期非常稀疏，
     * 如果第一段、第二段都严格按用户选定日期过滤，几乎无法撮合出中转方案。
     * 因此这里把"航班"视为该航线的可飞模板，由 convertToVOWithTargetDate 把展示日期统一改成用户选定日期。
     *
     * @param departureCity 出发城市
     * @param arrivalCity 到达城市
     * @param targetDate 用户选定的出发日期（仅用于设置展示日期与查询动态价格）
     * @return 该航线下可用航班列表（已转换为 VO，flightDate 已统一为 targetDate）
     */
    private List<FlightVO> queryRouteFlights(String departureCity, String arrivalCity, LocalDate targetDate) {
        LambdaQueryWrapper<Flight> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(Flight::getDepartureCity, departureCity)
               .like(Flight::getArrivalCity, arrivalCity)
               .eq(Flight::getStatus, 1)
               .orderByAsc(Flight::getDepartureTime);

        List<Flight> flights = this.list(wrapper);

        return flights.stream()
                .map(flight -> convertToVOWithTargetDate(flight, targetDate))
                .collect(Collectors.toList());
    }
    
    /**
     * 计算中转时间（分钟）
     *
     * @param firstFlight 第一段航班
     * @param secondFlight 第二段航班
     * @return 中转时间（分钟）
     */
    private int calculateTransferTime(FlightVO firstFlight, FlightVO secondFlight) {
        // 第一段到达时间
        LocalTime firstArrival = firstFlight.getArrivalTime();
        // 第二段出发时间
        LocalTime secondDeparture = secondFlight.getDepartureTime();
        
        // 计算时间差（分钟）
        long minutes = java.time.temporal.ChronoUnit.MINUTES.between(firstArrival, secondDeparture);
        
        // 如果是负数，说明第二段航班在第二天，加上一天的分钟数
        if (minutes < 0) {
            minutes += 24 * 60;
        }
        
        return (int) minutes;
    }
    
    /**
     * 构建中转航班VO
     *
     * @param firstFlight 第一段航班
     * @param secondFlight 第二段航班
     * @param transferCity 中转城市
     * @param transferTime 中转时间（分钟）
     * @return 中转航班VO
     */
    private TransferFlightVO buildTransferFlightVO(FlightVO firstFlight, FlightVO secondFlight, 
                                                    String transferCity, int transferTime) {
        TransferFlightVO transferFlight = new TransferFlightVO();
        transferFlight.setFirstFlight(firstFlight);
        transferFlight.setSecondFlight(secondFlight);
        transferFlight.setTransferCity(transferCity);
        transferFlight.setTransferTime(transferTime);
        transferFlight.setFlightDate(firstFlight.getFlightDate());
        transferFlight.setDepartureCity(firstFlight.getDepartureCity());
        transferFlight.setArrivalCity(secondFlight.getArrivalCity());
        
        // 计算总价格
        BigDecimal totalEconomy = firstFlight.getEconomyPrice().add(secondFlight.getEconomyPrice());
        BigDecimal totalBusiness = firstFlight.getBusinessPrice().add(secondFlight.getBusinessPrice());
        BigDecimal totalFirst = firstFlight.getFirstPrice().add(secondFlight.getFirstPrice());
        
        transferFlight.setTotalEconomyPrice(totalEconomy);
        transferFlight.setTotalBusinessPrice(totalBusiness);
        transferFlight.setTotalFirstPrice(totalFirst);
        
        // 计算总行程时间
        int totalTravelTime = calculateTotalTravelTime(firstFlight, secondFlight);
        transferFlight.setTotalTravelTime(totalTravelTime);
        
        // 计算推荐指数和理由
        calculateRecommendation(transferFlight, transferTime);
        
        return transferFlight;
    }
    
    /**
     * 计算总行程时间（分钟）
     *
     * @param firstFlight 第一段航班
     * @param secondFlight 第二段航班
     * @return 总行程时间（分钟）
     */
    private int calculateTotalTravelTime(FlightVO firstFlight, FlightVO secondFlight) {
        // 第一段出发时间
        LocalTime firstDeparture = firstFlight.getDepartureTime();
        // 第二段到达时间
        LocalTime secondArrival = secondFlight.getArrivalTime();
        
        long minutes = java.time.temporal.ChronoUnit.MINUTES.between(firstDeparture, secondArrival);
        
        // 如果是负数，说明第二天到达
        if (minutes < 0) {
            minutes += 24 * 60;
        }
        
        return (int) minutes;
    }
    
    /**
     * 计算推荐指数和理由
     *
     * @param transferFlight 中转航班
     * @param transferTime 中转时间
     */
    private void calculateRecommendation(TransferFlightVO transferFlight, int transferTime) {
        int recommendLevel = 3; // 默认3星
        String recommendReason = "";
        
        // 根据中转时间评估
        if (transferTime >= 90 && transferTime <= 180) {
            // 1.5-3小时中转，最佳
            recommendLevel = 5;
            recommendReason = "中转时间合理，推荐";
        } else if (transferTime >= 60 && transferTime < 90) {
            // 1-1.5小时中转，较紧张
            recommendLevel = 4;
            recommendReason = "中转时间较紧凑，请注意时间";
        } else if (transferTime > 180 && transferTime <= 300) {
            // 3-5小时中转，较长
            recommendLevel = 3;
            recommendReason = "中转时间较长，可在机场休息";
        } else {
            // 其他情况
            recommendLevel = 2;
            recommendReason = "中转时间不太理想";
        }
        
        // 根据总价格调整
        BigDecimal totalEconomy = transferFlight.getTotalEconomyPrice();
        if (totalEconomy.compareTo(new BigDecimal("1000")) < 0) {
            recommendLevel = Math.min(5, recommendLevel + 1);
            recommendReason += "，价格优惠";
        }
        
        transferFlight.setRecommendLevel(recommendLevel);
        transferFlight.setRecommendReason(recommendReason);
    }
}
