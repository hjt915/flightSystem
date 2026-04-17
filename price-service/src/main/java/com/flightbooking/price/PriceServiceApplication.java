package com.flightbooking.price;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 价格服务启动类
 * 
 * 核心业务：机票价格管理、价格调整
 * 
 * 功能模块：
 * 1. 机票价格查询
 * 2. 价格调整管理
 * 3. 舱位价格系数管理
 * 4. 价格修改日志
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@SpringBootApplication(scanBasePackages = {"com.flightbooking.price", "com.flightbooking.common"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.flightbooking.price.feign")
@MapperScan("com.flightbooking.price.mapper")
public class PriceServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PriceServiceApplication.class, args);
        System.out.println("============================================");
        System.out.println("价格服务启动成功！");
        System.out.println("服务端口：8082");
        System.out.println("Swagger文档：http://localhost:8082/doc.html");
        System.out.println("============================================");
    }
}
