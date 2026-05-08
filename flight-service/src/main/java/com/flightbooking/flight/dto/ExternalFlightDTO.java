package com.flightbooking.flight.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 外部航班数据DTO
 * 用于接收第三方API返回的航班数据
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Data
public class ExternalFlightDTO {

    /**
     * 航班号
     */
    private String flightNo;

    /**
     * 航空公司名称
     */
    private String airline;

    /**
     * 出发城市
     */
    private String departureCity;

    /**
     * 到达城市
     */
    private String arrivalCity;

    /**
     * 出发机场
     */
    private String departureAirport;

    /**
     * 到达机场
     */
    private String arrivalAirport;

    /**
     * 出发日期
     */
    private LocalDate flightDate;

    /**
     * 起飞时间
     */
    private LocalTime departureTime;

    /**
     * 到达时间
     */
    private LocalTime arrivalTime;

    /**
     * 机型
     */
    private String aircraftType;

    /**
     * 经济舱价格
     */
    private BigDecimal economyPrice;

    /**
     * 商务舱价格
     */
    private BigDecimal businessPrice;

    /**
     * 头等舱价格
     */
    private BigDecimal firstPrice;

    /**
     * 经济舱剩余座位
     */
    private Integer economyRemain;

    /**
     * 商务舱剩余座位
     */
    private Integer businessRemain;

    /**
     * 头等舱剩余座位
     */
    private Integer firstRemain;

    /**
     * 航班状态：1-正常，0-取消，2-延误
     */
    private Integer status;

    /**
     * 总座位数（经济舱）
     */
    private Integer economySeats;

    /**
     * 总座位数（商务舱）
     */
    private Integer businessSeats;

    /**
     * 总座位数（头等舱）
     */
    private Integer firstSeats;
}
