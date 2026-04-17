package com.flightbooking.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * API网关启动类
 *
 * 作为系统的统一入口，负责：
 * 1. 请求路由转发到各个微服务
 * 2. 跨域处理
 * 3. 负载均衡
 * 4. 统一的请求过滤
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
@EnableDiscoveryClient
public class GatewayServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayServerApplication.class, args);
        System.out.println("============================================");
        System.out.println("API网关启动成功！");
        System.out.println("访问地址：http://localhost:8080");
        System.out.println("============================================");
    }
}
