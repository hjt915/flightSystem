package com.flightbooking.flight.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.flightbooking.common.entity.Flight;
import com.flightbooking.common.entity.FlightPrice;
import com.flightbooking.flight.dto.ExternalFlightDTO;
import com.flightbooking.flight.mapper.FlightMapper;
import com.flightbooking.flight.mapper.FlightPriceMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 航班数据同步服务
 * 负责从外部API获取航班数据并同步到本地数据库
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Slf4j
@Service
public class FlightDataSyncService {

    @Autowired
    private FlightMapper flightMapper;

    @Autowired
    private FlightPriceMapper flightPriceMapper;

    @Autowired
    private ExternalFlightApiService externalFlightApiService;

    /**
     * 同步指定航线的航班数据
     *
     * @param departureCity 出发城市
     * @param arrivalCity 到达城市
     * @param flightDate 航班日期
     * @return 同步的航班数量
     */
    @Transactional(rollbackFor = Exception.class)
    public int syncFlights(String departureCity, String arrivalCity, LocalDate flightDate) {
        log.info("开始同步航班数据：{} -> {}, 日期：{}", departureCity, arrivalCity, flightDate);

        try {
            // 从外部API获取航班数据
            List<ExternalFlightDTO> externalFlights = externalFlightApiService.queryFlights(
                    departureCity, arrivalCity, flightDate);

            if (externalFlights == null || externalFlights.isEmpty()) {
                log.warn("外部API未返回航班数据");
                return 0;
            }

            log.info("从外部API获取到 {} 个航班", externalFlights.size());

            int syncCount = 0;
            for (ExternalFlightDTO externalFlight : externalFlights) {
                try {
                    // 同步单个航班
                    syncSingleFlight(externalFlight);
                    syncCount++;
                } catch (Exception e) {
                    log.error("同步航班失败：{}", externalFlight.getFlightNo(), e);
                }
            }

            log.info("航班数据同步完成，共同步 {} 个航班", syncCount);
            return syncCount;

        } catch (Exception e) {
            log.error("同步航班数据异常", e);
            throw new RuntimeException("同步航班数据失败", e);
        }
    }

    /**
     * 同步单个航班数据
     *
     * @param externalFlight 外部航班数据
     */
    @Transactional(rollbackFor = Exception.class)
    public void syncSingleFlight(ExternalFlightDTO externalFlight) {
        // 检查航班是否已存在
        LambdaQueryWrapper<Flight> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Flight::getFlightNo, externalFlight.getFlightNo())
                   .eq(Flight::getFlightDate, externalFlight.getFlightDate());
        
        Flight existingFlight = flightMapper.selectOne(queryWrapper);

        if (existingFlight != null) {
            // 更新现有航班
            updateFlight(existingFlight, externalFlight);
        } else {
            // 插入新航班
            insertNewFlight(externalFlight);
        }
    }

    /**
     * 插入新航班
     */
    private void insertNewFlight(ExternalFlightDTO externalFlight) {
        Flight flight = new Flight();
        flight.setFlightNo(externalFlight.getFlightNo());
        flight.setAirline(externalFlight.getAirline());
        flight.setDepartureCity(externalFlight.getDepartureCity());
        flight.setArrivalCity(externalFlight.getArrivalCity());
        flight.setDepartureAirport(externalFlight.getDepartureAirport());
        flight.setArrivalAirport(externalFlight.getArrivalAirport());
        flight.setFlightDate(externalFlight.getFlightDate());
        flight.setDepartureTime(externalFlight.getDepartureTime());
        flight.setArrivalTime(externalFlight.getArrivalTime());
        flight.setAircraftType(externalFlight.getAircraftType());
        
        // 设置座位数
        flight.setEconomySeats(externalFlight.getEconomySeats());
        flight.setBusinessSeats(externalFlight.getBusinessSeats());
        flight.setFirstSeats(externalFlight.getFirstSeats());
        
        // 设置剩余座位
        flight.setEconomyRemain(externalFlight.getEconomyRemain());
        flight.setBusinessRemain(externalFlight.getBusinessRemain());
        flight.setFirstRemain(externalFlight.getFirstRemain());
        
        // 设置基础价格（使用经济舱价格作为基础价格）
        flight.setBasePrice(externalFlight.getEconomyPrice());
        
        flight.setStatus(externalFlight.getStatus());

        flightMapper.insert(flight);
        log.info("插入新航班：{}", externalFlight.getFlightNo());

        // 同步价格数据
        syncFlightPrice(flight.getId(), externalFlight);
    }

    /**
     * 更新现有航班
     */
    private void updateFlight(Flight existingFlight, ExternalFlightDTO externalFlight) {
        existingFlight.setAirline(externalFlight.getAirline());
        existingFlight.setDepartureAirport(externalFlight.getDepartureAirport());
        existingFlight.setArrivalAirport(externalFlight.getArrivalAirport());
        existingFlight.setDepartureTime(externalFlight.getDepartureTime());
        existingFlight.setArrivalTime(externalFlight.getArrivalTime());
        existingFlight.setAircraftType(externalFlight.getAircraftType());
        
        // 更新座位信息
        existingFlight.setEconomySeats(externalFlight.getEconomySeats());
        existingFlight.setBusinessSeats(externalFlight.getBusinessSeats());
        existingFlight.setFirstSeats(externalFlight.getFirstSeats());
        existingFlight.setEconomyRemain(externalFlight.getEconomyRemain());
        existingFlight.setBusinessRemain(externalFlight.getBusinessRemain());
        existingFlight.setFirstRemain(externalFlight.getFirstRemain());
        
        existingFlight.setBasePrice(externalFlight.getEconomyPrice());
        existingFlight.setStatus(externalFlight.getStatus());

        flightMapper.updateById(existingFlight);
        log.info("更新航班：{}", externalFlight.getFlightNo());

        // 同步价格数据
        syncFlightPrice(existingFlight.getId(), externalFlight);
    }

    /**
     * 同步航班价格数据
     */
    private void syncFlightPrice(Long flightId, ExternalFlightDTO externalFlight) {
        // 查询是否已有价格记录
        LambdaQueryWrapper<FlightPrice> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(FlightPrice::getFlightId, flightId)
                   .eq(FlightPrice::getEffectiveDate, externalFlight.getFlightDate());
        
        FlightPrice existingPrice = flightPriceMapper.selectOne(queryWrapper);

        BigDecimal basePrice = externalFlight.getEconomyPrice();

        if (existingPrice != null) {
            // 更新价格
            existingPrice.setEconomyDiscount(BigDecimal.ONE);
            existingPrice.setBusinessDiscount(
                externalFlight.getBusinessPrice().divide(basePrice, 2, BigDecimal.ROUND_HALF_UP));
            existingPrice.setFirstDiscount(
                externalFlight.getFirstPrice().divide(basePrice, 2, BigDecimal.ROUND_HALF_UP));
            
            flightPriceMapper.updateById(existingPrice);
        } else {
            // 插入新价格记录
            FlightPrice price = new FlightPrice();
            price.setFlightId(flightId);
            price.setEffectiveDate(externalFlight.getFlightDate());
            price.setEconomyDiscount(BigDecimal.ONE);
            price.setBusinessDiscount(
                externalFlight.getBusinessPrice().divide(basePrice, 2, BigDecimal.ROUND_HALF_UP));
            price.setFirstDiscount(
                externalFlight.getFirstPrice().divide(basePrice, 2, BigDecimal.ROUND_HALF_UP));
            
            flightPriceMapper.insert(price);
        }

        log.info("同步航班价格：flightId={}", flightId);
    }
}
