package com.flightbooking.common.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 创建订单DTO
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Data
@ApiModel("创建订单请求参数")
public class OrderCreateDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "航班ID不能为空")
    @ApiModelProperty(value = "航班ID", required = true)
    private Long flightId;

    @ApiModelProperty("用户ID（订单所属用户）")
    private Long userId;

    @NotBlank(message = "舱位等级不能为空")
    @ApiModelProperty(value = "舱位等级：ECONOMY-经济舱，BUSINESS-商务舱，FIRST-头等舱", required = true)
    private String seatClass;

    @NotBlank(message = "乘客姓名不能为空")
    @ApiModelProperty(value = "乘客姓名", required = true)
    private String passengerName;

    @NotBlank(message = "乘客身份证号不能为空")
    @ApiModelProperty(value = "乘客身份证号", required = true)
    private String passengerIdCard;

    @NotBlank(message = "乘客手机号不能为空")
    @ApiModelProperty(value = "乘客手机号", required = true)
    private String passengerPhone;

    @ApiModelProperty("乘客类型：ADULT-成人，CHILD-儿童，INFANT-婴儿")
    private String passengerType = "ADULT";

    @ApiModelProperty("订单金额")
    private BigDecimal amount;

    @ApiModelProperty("备注")
    private String remark;
}
