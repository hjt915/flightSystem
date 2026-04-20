package com.flightbooking.flight;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * 航班数据初始化工具
 * 用于在系统启动时插入全国各机场航班数据
 * 
 * 使用方法：
 * 1. 取消注释 @Component 注解
 * 2. 启动 FlightServiceApplication
 * 3. 数据插入完成后，再次注释掉 @Component
 * 4. 重启应用
 */
// @Component  // 需要时取消注释
public class FlightDataInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public FlightDataInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) throws Exception {
        System.out.println("========================================");
        System.out.println("开始初始化航班数据...");
        System.out.println("========================================");

        // 示例：插入航班数据
        insertFlight("CA1501", "中国国际航空", "北京", "上海", 
                "首都国际机场", "浦东国际机场", 
                1, "06:30:00", "08:45:00", "波音737-800", 
                150, 20, 8, 850.00);

        insertFlight("CA1301", "中国国际航空", "北京", "广州", 
                "首都国际机场", "白云国际机场", 
                1, "07:00:00", "10:15:00", "空客A330", 
                250, 35, 10, 1350.00);

        insertFlight("MU5678", "中国东方航空", "上海", "北京", 
                "浦东国际机场", "首都国际机场", 
                1, "14:00:00", "16:30:00", "空客A320", 
                160, 24, 8, 850.00);

        // 可以继续添加更多航班...

        System.out.println("========================================");
        System.out.println("航班数据初始化完成！");
        System.out.println("========================================");
    }

    /**
     * 插入航班数据
     */
    private void insertFlight(String flightNo, String airline, 
                             String departureCity, String arrivalCity,
                             String departureAirport, String arrivalAirport,
                             int dayOffset, String departureTime, String arrivalTime,
                             String aircraftType, 
                             int economySeats, int businessSeats, int firstSeats,
                             double basePrice) {
        try {
            LocalDate flightDate = LocalDate.now().plusDays(dayOffset);
            int economyRemain = (int) (economySeats * 0.8);
            int businessRemain = (int) (businessSeats * 0.8);
            int firstRemain = (int) (firstSeats * 0.8);

            String sql = "INSERT INTO flight (flight_no, airline, departure_city, arrival_city, " +
                        "departure_airport, arrival_airport, flight_date, departure_time, arrival_time, " +
                        "aircraft_type, economy_seats, business_seats, first_seats, " +
                        "economy_remain, business_remain, first_remain, base_price, status) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1)";

            jdbcTemplate.update(sql, flightNo, airline, departureCity, arrivalCity,
                    departureAirport, arrivalAirport, flightDate, departureTime, arrivalTime,
                    aircraftType, economySeats, businessSeats, firstSeats,
                    economyRemain, businessRemain, firstRemain, basePrice);

            System.out.println("✓ 插入航班: " + flightNo + " " + departureCity + " → " + arrivalCity);
        } catch (Exception e) {
            System.err.println("✗ 插入航班失败: " + flightNo + " - " + e.getMessage());
        }
    }
}
