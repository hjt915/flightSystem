package com.flightbooking.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * 航班信息VO
 * 用于前端展示
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Data
@ApiModel("航班信息视图对象")
public class FlightVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("航班ID")
    private Long id;

    @ApiModelProperty("航班号")
    private String flightNo;

    @ApiModelProperty("航空公司")
    private String airline;

    @ApiModelProperty("出发城市")
    private String departureCity;

    @ApiModelProperty("到达城市")
    private String arrivalCity;

    @ApiModelProperty("出发机场")
    private String departureAirport;

    @ApiModelProperty("到达机场")
    private String arrivalAirport;

    @ApiModelProperty("出发日期")
    private LocalDate flightDate;

    @ApiModelProperty("起飞时间")
    private LocalTime departureTime;

    @ApiModelProperty("到达时间")
    private LocalTime arrivalTime;

    @ApiModelProperty("机型")
    private String aircraftType;

    @ApiModelProperty("基础价格（经济舱原价）")
    private BigDecimal basePrice;

    @ApiModelProperty("经济舱总座位数")
    private Integer economySeats;

    @ApiModelProperty("商务舱总座位数")
    private Integer businessSeats;

    @ApiModelProperty("头等舱总座位数")
    private Integer firstSeats;

    @ApiModelProperty("经济舱价格")
    private BigDecimal economyPrice;

    @ApiModelProperty("商务舱价格")
    private BigDecimal businessPrice;

    @ApiModelProperty("头等舱价格")
    private BigDecimal firstPrice;

    @ApiModelProperty("经济舱剩余座位")
    private Integer economyRemain;

    @ApiModelProperty("商务舱剩余座位")
    private Integer businessRemain;

    @ApiModelProperty("头等舱剩余座位")
    private Integer firstRemain;

    @ApiModelProperty("经济舱锁定座位")
    private Integer economyLocked;

    @ApiModelProperty("商务舱锁定座位")
    private Integer businessLocked;

    @ApiModelProperty("头等舱锁定座位")
    private Integer firstLocked;

    @ApiModelProperty("航班状态：0-取消，1-正常，2-延误")
    private Integer status;

    @ApiModelProperty("航班状态描述")
    private String statusDesc;
}
