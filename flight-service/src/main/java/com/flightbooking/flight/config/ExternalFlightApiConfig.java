package com.flightbooking.flight.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 外部航班API配置
 * 支持多种数据源：携程、飞猪、航班管家等
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "flight.external-api")
public class ExternalFlightApiConfig {

    /**
     * API数据源类型
     * 可选值：ctrip（携程）、feizhu（飞猪）、variflight（航班管家）、mock（模拟数据）
     */
    private String provider = "mock";

    /**
     * API基础URL
     */
    private String baseUrl;

    /**
     * API密钥/Token
     */
    private String apiKey;

    /**
     * API密钥（Secret）
     */
    private String apiSecret;

    /**
     * 连接超时时间（毫秒）
     */
    private int connectTimeout = 5000;

    /**
     * 读取超时时间（毫秒）
     */
    private int readTimeout = 10000;

    /**
     * 是否启用自动同步
     */
    private boolean autoSync = false;

    /**
     * 同步间隔（分钟）
     */
    private int syncIntervalMinutes = 60;

    /**
     * 是否启用数据缓存
     */
    private boolean enableCache = true;

    /**
     * 缓存过期时间（小时）
     */
    private int cacheExpireHours = 2;
}
