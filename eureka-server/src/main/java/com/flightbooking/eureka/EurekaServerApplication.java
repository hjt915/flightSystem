package com.flightbooking.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Eureka注册中心启动类
 * 
 * 微服务架构中的服务注册与发现中心
 * 所有微服务都需要在此注册，实现服务间的自动发现
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
        System.out.println("============================================");
        System.out.println("Eureka注册中心启动成功！");
        System.out.println("访问地址：http://localhost:8761");
        System.out.println("============================================");
    }
}
