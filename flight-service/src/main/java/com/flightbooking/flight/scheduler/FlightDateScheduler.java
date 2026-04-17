package com.flightbooking.flight.scheduler;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.flightbooking.common.entity.Flight;
import com.flightbooking.flight.mapper.FlightMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

/**
 * 航班日期定时更新任务
 * 每天自动更新航班日期，保持数据始终在未来一个月内可用
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Slf4j
@Component
public class FlightDateScheduler {

    @Autowired
    private FlightMapper flightMapper;

    /**
     * 每天凌晨2点执行航班日期更新
     * 将已过期的航班（日期在今天之前）更新为未来一个月的日期
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void updateFlightDates() {
        log.info("开始执行航班日期更新任务...");
        
        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);
        
        // 查询所有已过期的航班（日期在今天之前）
        LambdaQueryWrapper<Flight> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.lt(Flight::getFlightDate, today);
        
        List<Flight> expiredFlights = flightMapper.selectList(queryWrapper);
        
        if (expiredFlights.isEmpty()) {
            log.info("没有需要更新的过期航班");
            return;
        }
        
        log.info("发现 {} 个过期航班需要更新", expiredFlights.size());
        
        // 计算新的日期：今天 + 30天（即一个月后的日期）
        LocalDate newDate = today.plusDays(30);
        
        int updatedCount = 0;
        for (Flight flight : expiredFlights) {
            // 更新航班日期和重置座位数
            LambdaUpdateWrapper<Flight> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.eq(Flight::getId, flight.getId())
                    .set(Flight::getFlightDate, newDate)
                    // 重置剩余座位数为总座位数
                    .set(Flight::getEconomyRemain, flight.getEconomySeats())
                    .set(Flight::getBusinessRemain, flight.getBusinessSeats())
                    .set(Flight::getFirstRemain, flight.getFirstSeats())
                    // 确保航班状态为正常
                    .set(Flight::getStatus, 1);
            
            int result = flightMapper.update(null, updateWrapper);
            if (result > 0) {
                updatedCount++;
                log.debug("航班 {} 日期已从 {} 更新为 {}", 
                        flight.getFlightNo(), flight.getFlightDate(), newDate);
            }
        }
        
        log.info("航班日期更新任务完成，共更新 {} 个航班", updatedCount);
    }
    
    /**
     * 每天凌晨3点执行航班数据初始化
     * 如果航班数量不足，自动创建新的航班数据
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void initializeFlights() {
        log.info("开始执行航班数据初始化检查...");
        
        LocalDate today = LocalDate.now();
        LocalDate maxDate = today.plusMonths(1);
        
        // 查询未来一个月内的航班数量
        LambdaQueryWrapper<Flight> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.ge(Flight::getFlightDate, today)
                .le(Flight::getFlightDate, maxDate);
        
        long count = flightMapper.selectCount(queryWrapper);
        
        log.info("未来一个月内共有 {} 个航班", count);
        
        // 如果航班数量少于50个，创建更多航班
        if (count < 50) {
            log.info("航班数量不足，需要创建更多航班");
            createAdditionalFlights(today, maxDate, 50 - (int) count);
        }
    }
    
    /**
     * 创建额外的航班数据
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param needCount 需要创建的数量
     */
    private void createAdditionalFlights(LocalDate startDate, LocalDate endDate, int needCount) {
        // 这里可以实现自动创建航班的逻辑
        // 例如：复制现有航班模板，创建新的航班数据
        log.info("需要创建 {} 个新航班", needCount);
        // 实际实现根据业务需求来创建航班
    }
}
