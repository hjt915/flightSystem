package com.flightbooking.eureka;

import de.codecentric.boot.admin.server.config.EnableAdminServer;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Eureka注册中心 + Spring Boot Admin 监控大屏 启动类
 *
 * 同一进程同时承担：
 * - 服务注册与发现（Eureka Server）
 * - 微服务监控大屏（健康状态 / JVM / 内存 / 线程 / 端点）
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@SpringBootApplication
@EnableEurekaServer
@EnableAdminServer
public class EurekaServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
        System.out.println("============================================");
        System.out.println("Eureka注册中心启动成功！");
        System.out.println("Eureka 控制台: http://localhost:8761");
        System.out.println("监控大屏 Admin: http://localhost:8761/wallboard");
        System.out.println("============================================");
    }
}
