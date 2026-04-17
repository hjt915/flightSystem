package com.flightbooking.flight.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.flightbooking.common.dto.FlightQueryDTO;
import com.flightbooking.common.entity.Flight;
import com.flightbooking.common.entity.FlightPrice;
import com.flightbooking.common.exception.BusinessException;
import com.flightbooking.common.result.PageResult;
import com.flightbooking.common.vo.FlightVO;
import com.flightbooking.flight.mapper.FlightMapper;
import com.flightbooking.flight.mapper.FlightPriceMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;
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

    /**
     * 分页查询航班
     * 每一天的航班信息：将数据库中的航班模板动态映射到查询日期
     * 使得用户查询任何一天都能看到当天的航班信息
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    public PageResult<FlightVO> queryFlightPage(FlightQueryDTO queryDTO) {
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

        // 出发城市条件
        if (StringUtils.hasText(queryDTO.getDepartureCity())) {
            wrapper.like(Flight::getDepartureCity, queryDTO.getDepartureCity());
        }

        // 到达城市条件
        if (StringUtils.hasText(queryDTO.getArrivalCity())) {
            wrapper.like(Flight::getArrivalCity, queryDTO.getArrivalCity());
        }

        // 航空公司条件
        if (StringUtils.hasText(queryDTO.getAirline())) {
            wrapper.like(Flight::getAirline, queryDTO.getAirline());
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

        return PageResult.build(
                resultPage.getCurrent(),
                resultPage.getSize(),
                resultPage.getTotal(),
                resultPage.getPages(),
                voList,
                resultPage.getCurrent() < resultPage.getPages(),
                resultPage.getCurrent() > 1
        );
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
     * 锁定座位
     *
     * @param flightId  航班ID
     * @param seatClass 舱位等级
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean lockSeat(Long flightId, String seatClass) {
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
        return result > 0;
    }

    /**
     * 解锁座位
     *
     * @param flightId  航班ID
     * @param seatClass 舱位等级
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean unlockSeat(Long flightId, String seatClass) {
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
        return result > 0;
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
}
