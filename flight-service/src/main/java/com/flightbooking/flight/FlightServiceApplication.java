package com.flightbooking.flight;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * 航班服务启动类
 * 
 * 核心业务：航班查询、航班信息管理
 * 
 * 功能模块：
 * 1. 航班信息增删改查
 * 2. 按条件查询航班（出发城市、到达城市、出发日期）
 * 3. 航班余量查询
 * 4. 扣减/恢复座位库存
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@SpringBootApplication(scanBasePackages = {"com.flightbooking.flight", "com.flightbooking.common"})
@EnableDiscoveryClient
@EnableFeignClients
@EnableScheduling
@MapperScan("com.flightbooking.flight.mapper")
public class FlightServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(FlightServiceApplication.class, args);
        System.out.println("============================================");
        System.out.println("航班服务启动成功！");
        System.out.println("服务端口：8081");
        System.out.println("Swagger文档：http://localhost:8081/doc.html");
        System.out.println("============================================");
    }
}
