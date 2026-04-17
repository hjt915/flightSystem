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

/**
 * 机票价格实体类
 * 对应数据库表：flight_price
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Data
@TableName("flight_price")
@ApiModel("机票价格实体")
public class FlightPrice implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 价格ID
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("价格ID")
    private Long id;

    /**
     * 航班ID
     */
    @ApiModelProperty("航班ID")
    private Long flightId;

    /**
     * 生效日期
     */
    @ApiModelProperty("生效日期")
    private LocalDate effectiveDate;

    /**
     * 经济舱价格
     */
    @ApiModelProperty("经济舱价格")
    private BigDecimal economyPrice;

    /**
     * 商务舱价格
     */
    @ApiModelProperty("商务舱价格")
    private BigDecimal businessPrice;

    /**
     * 头等舱价格
     */
    @ApiModelProperty("头等舱价格")
    private BigDecimal firstPrice;

    /**
     * 经济舱折扣（1.0表示原价）
     */
    @ApiModelProperty("经济舱折扣")
    private BigDecimal economyDiscount;

    /**
     * 商务舱折扣
     */
    @ApiModelProperty("商务舱折扣")
    private BigDecimal businessDiscount;

    /**
     * 头等舱折扣
     */
    @ApiModelProperty("头等舱折扣")
    private BigDecimal firstDiscount;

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
