package com.flightbooking.common.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 订单信息VO
 * 用于前端展示
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Data
@ApiModel("订单信息视图对象")
public class OrderVO implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("订单ID")
    private Long id;

    @ApiModelProperty("订单号")
    private String orderNo;

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("航班号")
    private String flightNo;

    @ApiModelProperty("航空公司")
    private String airline;

    @ApiModelProperty("出发城市")
    private String departureCity;

    @ApiModelProperty("到达城市")
    private String arrivalCity;

    @ApiModelProperty("出发日期")
    private LocalDate flightDate;

    @ApiModelProperty("起飞时间")
    private LocalTime departureTime;

    @ApiModelProperty("到达时间")
    private LocalTime arrivalTime;

    @ApiModelProperty("舱位等级")
    private String seatClass;

    @ApiModelProperty("舱位等级描述")
    private String seatClassDesc;

    @ApiModelProperty("乘客姓名")
    private String passengerName;

    @ApiModelProperty("乘客身份证号")
    private String passengerIdCard;

    @ApiModelProperty("乘客手机号")
    private String passengerPhone;

    @ApiModelProperty("订单金额")
    private BigDecimal amount;

    @ApiModelProperty("订单状态：0-待支付，1-已支付，2-已出票，3-已取消，4-已退款")
    private Integer status;

    @ApiModelProperty("订单状态描述")
    private String statusDesc;

    @ApiModelProperty("支付时间")
    private LocalDateTime payTime;

    @ApiModelProperty("创建时间")
    private LocalDateTime createTime;

    @ApiModelProperty("备注")
    private String remark;
}
