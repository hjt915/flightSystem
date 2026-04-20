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
 * 机票订单实体类
 * 对应数据库表：flight_order
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Data
@TableName("flight_order")
@ApiModel("机票订单实体")
public class FlightOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("订单ID")
    private Long id;

    /**
     * 订单号（唯一）
     */
    @ApiModelProperty("订单号")
    private String orderNo;

    /**
     * 用户ID（订单所属用户）
     */
    @ApiModelProperty("用户ID")
    private Long userId;

    /**
     * 航班ID
     */
    @ApiModelProperty("航班ID")
    private Long flightId;

    /**
     * 航班号
     */
    @ApiModelProperty("航班号")
    private String flightNo;

    /**
     * 航空公司
     */
    @ApiModelProperty("航空公司")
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
     * 舱位等级：ECONOMY-经济舱，BUSINESS-商务舱，FIRST-头等舱
     */
    @ApiModelProperty("舱位等级")
    private String seatClass;

    /**
     * 乘客ID
     */
    @ApiModelProperty("乘客ID")
    private Long passengerId;

    /**
     * 乘客姓名
     */
    @ApiModelProperty("乘客姓名")
    private String passengerName;

    /**
     * 乘客身份证号
     */
    @ApiModelProperty("乘客身份证号")
    private String passengerIdCard;

    /**
     * 乘客手机号
     */
    @ApiModelProperty("乘客手机号")
    private String passengerPhone;

    /**
     * 订单金额
     */
    @ApiModelProperty("订单金额")
    private BigDecimal amount;

    /**
     * 订单状态：0-待支付，1-已支付，2-已出票，3-已取消，4-已退款
     */
    @ApiModelProperty("订单状态")
    private Integer status;

    /**
     * 支付时间
     */
    @ApiModelProperty("支付时间")
    private LocalDateTime payTime;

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

    /**
     * 备注
     */
    @ApiModelProperty("备注")
    private String remark;
}
