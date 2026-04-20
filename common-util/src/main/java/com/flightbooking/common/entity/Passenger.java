package com.flightbooking.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 乘客信息实体类
 * 对应数据库表：passengers
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Data
@TableName("passengers")
@ApiModel("乘客信息实体")
public class Passenger implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 乘客ID
     */
    @TableId(type = IdType.AUTO)
    @ApiModelProperty("乘客ID")
    private Long id;

    /**
     * 乘客姓名
     */
    @ApiModelProperty("乘客姓名")
    private String name;

    /**
     * 身份证号
     */
    @ApiModelProperty("身份证号")
    private String idCard;

    /**
     * 手机号
     */
    @ApiModelProperty("手机号")
    private String phone;

    /**
     * 乘客类型：ADULT-成人，CHILD-儿童，INFANT-婴儿
     */
    @ApiModelProperty("乘客类型")
    private String type;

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
