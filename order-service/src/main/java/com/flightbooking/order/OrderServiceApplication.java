package com.flightbooking.order;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 订单服务启动类
 * 
 * 核心业务：机票预订、订单管理
 * 
 * 功能模块：
 * 1. 机票预订（选择航班、填写乘客信息、提交订单）
 * 2. 订单查询与管理
 * 3. 订单支付与取消
 * 4. 用户登录认证
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@SpringBootApplication(scanBasePackages = {"com.flightbooking.order", "com.flightbooking.common"})
@EnableDiscoveryClient
@EnableFeignClients(basePackages = "com.flightbooking.order.feign")
@MapperScan("com.flightbooking.order.mapper")
public class OrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
        System.out.println("============================================");
        System.out.println("订单服务启动成功！");
        System.out.println("服务端口：8083");
        System.out.println("Swagger文档：http://localhost:8083/doc.html");
        System.out.println("============================================");
    }
}
