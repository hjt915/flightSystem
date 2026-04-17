package com.flightbooking.price.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.flightbooking.common.entity.FlightPrice;
import com.flightbooking.common.exception.BusinessException;
import com.flightbooking.common.result.PageResult;
import com.flightbooking.common.result.Result;
import com.flightbooking.common.vo.FlightVO;
import com.flightbooking.price.feign.FlightFeignClient;
import com.flightbooking.price.mapper.FlightPriceMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 价格服务类
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PriceService extends ServiceImpl<FlightPriceMapper, FlightPrice> {

    private final FlightFeignClient flightFeignClient;

    // 舱位价格系数
    private static final BigDecimal ECONOMY_FACTOR = new BigDecimal("1.0");
    private static final BigDecimal BUSINESS_FACTOR = new BigDecimal("2.5");
    private static final BigDecimal FIRST_FACTOR = new BigDecimal("5.0");

    /**
     * 查询航班价格
     *
     * @param flightId 航班ID
     * @param date     日期
     * @return 价格信息
     */
    public FlightPrice getFlightPrice(Long flightId, LocalDate date) {
        // 查询航班基础价格
        Result<FlightVO> flightResult = flightFeignClient.getFlightById(flightId);
        if (!flightResult.isSuccess() || flightResult.getData() == null) {
            throw new BusinessException("航班不存在");
        }
        FlightVO flight = flightResult.getData();

        // 查询价格配置
        FlightPrice price = baseMapper.selectByFlightIdAndDate(flightId, date);

        if (price == null) {
            // 如果没有配置价格，使用航班价格计算
            price = calculateDefaultPrice(flight, date);
        } else {
            // 补充价格信息，使用经济舱价格作为基础价格
            BigDecimal basePrice = flight.getEconomyPrice();
            if (basePrice == null) {
                basePrice = new BigDecimal("500");
            }
            price.setEconomyPrice(calculateSeatPrice(basePrice, price.getEconomyDiscount(), ECONOMY_FACTOR));
            price.setBusinessPrice(calculateSeatPrice(basePrice, price.getBusinessDiscount(), BUSINESS_FACTOR));
            price.setFirstPrice(calculateSeatPrice(basePrice, price.getFirstDiscount(), FIRST_FACTOR));
        }

        return price;
    }

    /**
     * 计算默认价格
     *
     * @param flight 航班信息
     * @param date   日期
     * @return 价格信息
     */
    private FlightPrice calculateDefaultPrice(FlightVO flight, LocalDate date) {
        FlightPrice price = new FlightPrice();
        price.setFlightId(flight.getId());
        price.setEffectiveDate(date);

        // 使用经济舱价格作为基础价格
        BigDecimal basePrice = flight.getEconomyPrice();
        if (basePrice == null) {
            basePrice = new BigDecimal("500");
        }

        // 默认无折扣
        price.setEconomyDiscount(new BigDecimal("1.0"));
        price.setBusinessDiscount(new BigDecimal("1.0"));
        price.setFirstDiscount(new BigDecimal("1.0"));

        // 计算各舱位价格
        price.setEconomyPrice(basePrice.multiply(ECONOMY_FACTOR).setScale(2, RoundingMode.HALF_UP));
        price.setBusinessPrice(basePrice.multiply(BUSINESS_FACTOR).setScale(2, RoundingMode.HALF_UP));
        price.setFirstPrice(basePrice.multiply(FIRST_FACTOR).setScale(2, RoundingMode.HALF_UP));

        return price;
    }

    /**
     * 计算舱位价格
     *
     * @param basePrice 基础价格
     * @param discount  折扣
     * @param factor    舱位系数
     * @return 舱位价格
     */
    private BigDecimal calculateSeatPrice(BigDecimal basePrice, BigDecimal discount, BigDecimal factor) {
        if (basePrice == null) {
            basePrice = new BigDecimal("500");
        }
        if (discount == null) {
            discount = new BigDecimal("1.0");
        }
        return basePrice.multiply(factor).multiply(discount).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * 分页查询价格列表
     *
     * @param flightId 航班ID
     * @param current  当前页
     * @param size     每页大小
     * @return 分页结果
     */
    public PageResult<FlightPrice> queryPricePage(Long flightId, Long current, Long size) {
        LambdaQueryWrapper<FlightPrice> wrapper = new LambdaQueryWrapper<>();

        if (flightId != null) {
            wrapper.eq(FlightPrice::getFlightId, flightId);
        }

        wrapper.orderByDesc(FlightPrice::getEffectiveDate);

        Page<FlightPrice> page = new Page<>(current, size);
        Page<FlightPrice> resultPage = this.page(page, wrapper);

        return PageResult.fromMyBatisPage(resultPage);
    }

    /**
     * 新增或更新价格配置
     *
     * @param price 价格信息
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean saveOrUpdatePrice(FlightPrice price) {
        // 验证航班是否存在
        Result<FlightVO> flightResult = flightFeignClient.getFlightById(price.getFlightId());
        if (!flightResult.isSuccess() || flightResult.getData() == null) {
            throw new BusinessException("航班不存在");
        }

        // 查询是否已存在
        FlightPrice existPrice = baseMapper.selectByFlightIdAndDate(
                price.getFlightId(), price.getEffectiveDate());

        if (existPrice != null) {
            // 更新
            price.setId(existPrice.getId());
            return this.updateById(price);
        } else {
            // 新增
            return this.save(price);
        }
    }

    /**
     * 删除价格配置
     *
     * @param id 价格ID
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean deletePrice(Long id) {
        return this.removeById(id);
    }

    /**
     * 批量设置价格
     *
     * @param flightId 航班ID
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param economyDiscount 经济舱折扣
     * @param businessDiscount 商务舱折扣
     * @param firstDiscount 头等舱折扣
     * @return 设置结果
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean batchSetPrice(Long flightId, LocalDate startDate, LocalDate endDate,
                                  BigDecimal economyDiscount, BigDecimal businessDiscount,
                                  BigDecimal firstDiscount) {
        // 验证航班是否存在
        Result<FlightVO> flightResult = flightFeignClient.getFlightById(flightId);
        if (!flightResult.isSuccess() || flightResult.getData() == null) {
            throw new BusinessException("航班不存在");
        }

        LocalDate currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {
            FlightPrice price = new FlightPrice();
            price.setFlightId(flightId);
            price.setEffectiveDate(currentDate);
            price.setEconomyDiscount(economyDiscount);
            price.setBusinessDiscount(businessDiscount);
            price.setFirstDiscount(firstDiscount);

            saveOrUpdatePrice(price);
            currentDate = currentDate.plusDays(1);
        }

        return true;
    }
}
