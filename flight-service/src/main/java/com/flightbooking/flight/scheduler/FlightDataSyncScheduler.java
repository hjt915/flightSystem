package com.flightbooking.flight.scheduler;

import com.flightbooking.flight.config.ExternalFlightApiConfig;
import com.flightbooking.flight.service.FlightDataSyncService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

/**
 * 航班数据定时同步任务
 * 定期从外部API同步航班数据到本地数据库
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Slf4j
@Component
public class FlightDataSyncScheduler {

    @Autowired
    private FlightDataSyncService flightDataSyncService;

    @Autowired
    private ExternalFlightApiConfig apiConfig;

    /**
     * 定时同步航班数据
     * 根据配置的间隔时间执行
     * 默认每小时执行一次（3600000毫秒）
     */
    @Scheduled(fixedRate = 3600000)  // 60分钟 × 60000毫秒 = 3600000毫秒（1小时）
    public void scheduledSyncFlightData() {
        if (!apiConfig.isAutoSync()) {
            log.debug("自动同步未启用，跳过定时任务");
            return;
        }

        log.info("========== 开始定时同步航班数据 ==========");

        try {
            // 定义需要同步的热门航线
            List<String[]> popularRoutes = Arrays.asList(
                    new String[]{"北京", "上海"},
                    new String[]{"上海", "北京"},
                    new String[]{"北京", "广州"},
                    new String[]{"广州", "北京"},
                    new String[]{"上海", "深圳"},
                    new String[]{"深圳", "上海"},
                    new String[]{"北京", "深圳"},
                    new String[]{"深圳", "北京"},
                    new String[]{"上海", "成都"},
                    new String[]{"成都", "上海"}
            );

            // 同步未来7天的航班
            LocalDate today = LocalDate.now();
            int totalSynced = 0;

            for (int i = 0; i < 7; i++) {
                LocalDate targetDate = today.plusDays(i);

                for (String[] route : popularRoutes) {
                    try {
                        int count = flightDataSyncService.syncFlights(
                                route[0], route[1], targetDate);
                        totalSynced += count;
                        
                        log.info("同步航线 {} -> {} ({}) 完成，共同步 {} 个航班",
                                route[0], route[1], targetDate, count);
                    } catch (Exception e) {
                        log.error("同步航线 {} -> {} ({}) 失败",
                                route[0], route[1], targetDate, e);
                    }
                }
            }

            log.info("========== 定时同步航班数据完成，共同步 {} 个航班 ==========", totalSynced);

        } catch (Exception e) {
            log.error("定时同步航班数据异常", e);
        }
    }

    /**
     * 每天凌晨2点执行全量同步
     * 同步未来30天的航班数据
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void dailyFullSync() {
        if (!apiConfig.isAutoSync()) {
            log.debug("自动同步未启用，跳过全量同步");
            return;
        }

        log.info("========== 开始每日全量同步航班数据 ==========");

        try {
            // 定义需要全量同步的航线
            List<String[]> allRoutes = Arrays.asList(
                    new String[]{"北京", "上海"},
                    new String[]{"上海", "北京"},
                    new String[]{"北京", "广州"},
                    new String[]{"广州", "北京"},
                    new String[]{"北京", "深圳"},
                    new String[]{"深圳", "北京"},
                    new String[]{"上海", "深圳"},
                    new String[]{"深圳", "上海"},
                    new String[]{"上海", "成都"},
                    new String[]{"成都", "上海"},
                    new String[]{"广州", "成都"},
                    new String[]{"成都", "广州"},
                    new String[]{"北京", "杭州"},
                    new String[]{"杭州", "北京"}
            );

            LocalDate today = LocalDate.now();
            int totalSynced = 0;

            // 同步未来30天
            for (int i = 0; i < 30; i++) {
                LocalDate targetDate = today.plusDays(i);

                for (String[] route : allRoutes) {
                    try {
                        int count = flightDataSyncService.syncFlights(
                                route[0], route[1], targetDate);
                        totalSynced += count;
                    } catch (Exception e) {
                        log.error("全量同步航线 {} -> {} 失败", route[0], route[1], e);
                    }
                }
            }

            log.info("========== 每日全量同步完成，共同步 {} 个航班 ==========", totalSynced);

        } catch (Exception e) {
            log.error("每日全量同步异常", e);
        }
    }
}
