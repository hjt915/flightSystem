package com.flightbooking.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 航班实体类
 * 对应数据库表：flight
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Data
@TableName("flight")
@ApiModel("航班实体")
public class Flight implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 航班ID
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("航班ID")
    private Long id;

    /**
     * 航班号（如：CA1234）
     */
    @ApiModelProperty("航班号")
    private String flightNo;

    /**
     * 航空公司名称
     */
    @ApiModelProperty("航空公司名称")
    private String airline;

    /**
     * 出发城市
     */
    @ApiModelProperty("出发城市")
    private String departureCity;

    /**
     * 到达城市
     */
    @ApiModelProperty("到达城市")
    private String arrivalCity;

    /**
     * 出发机场
     */
    @ApiModelProperty("出发机场")
    private String departureAirport;
    
    /**
     * 出发机场代码（如：PEK）
     */
    @ApiModelProperty("出发机场代码")
    private String departureAirportCode;

    /**
     * 到达机场
     */
    @ApiModelProperty("到达机场")
    private String arrivalAirport;
    
    /**
     * 到达机场代码（如：PVG）
     */
    @ApiModelProperty("到达机场代码")
    private String arrivalAirportCode;

    /**
     * 出发日期
     */
    @ApiModelProperty("出发日期")
    private LocalDate flightDate;

    /**
     * 起飞时间
     */
    @ApiModelProperty("起飞时间")
    private LocalTime departureTime;

    /**
     * 到达时间
     */
    @ApiModelProperty("到达时间")
    private LocalTime arrivalTime;

    /**
     * 机型
     */
    @ApiModelProperty("机型")
    private String aircraftType;

    /**
     * 经济舱座位数
     */
    @ApiModelProperty("经济舱座位数")
    private Integer economySeats;

    /**
     * 商务舱座位数
     */
    @ApiModelProperty("商务舱座位数")
    private Integer businessSeats;

    /**
     * 头等舱座位数
     */
    @ApiModelProperty("头等舱座位数")
    private Integer firstSeats;

    /**
     * 经济舱剩余座位
     */
    @ApiModelProperty("经济舱剩余座位")
    private Integer economyRemain;

    /**
     * 商务舱剩余座位
     */
    @ApiModelProperty("商务舱剩余座位")
    private Integer businessRemain;

    /**
     * 头等舱剩余座位
     */
    @ApiModelProperty("头等舱剩余座位")
    private Integer firstRemain;

    /**
     * 经济舱锁定座位
     */
    @ApiModelProperty("经济舱锁定座位")
    private Integer economyLocked;

    /**
     * 商务舱锁定座位
     */
    @ApiModelProperty("商务舱锁定座位")
    private Integer businessLocked;

    /**
     * 头等舱锁定座位
     */
    @ApiModelProperty("头等舱锁定座位")
    private Integer firstLocked;

    /**
     * 基础价格
     */
    @ApiModelProperty("基础价格")
    private BigDecimal basePrice;

    /**
     * 航班状态：0-取消，1-正常，2-延误
     */
    @ApiModelProperty("航班状态：0-取消，1-正常，2-延误")
    private Integer status;

    /**
     * 创建时间
     */
    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty("更新时间")
    private LocalDateTime updateTime;
}
