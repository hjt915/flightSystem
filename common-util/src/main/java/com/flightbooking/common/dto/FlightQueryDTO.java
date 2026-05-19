package com.flightbooking.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 航班查询DTO
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Data
@Schema(description = "航班查询请求参数")
public class FlightQueryDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "出发省份")
    private String departureProvince;

    @Schema(description = "出发城市")
    private String departureCity;

    @Schema(description = "到达省份")
    private String arrivalProvince;

    @Schema(description = "到达城市")
    private String arrivalCity;

    @Schema(description = "出发日期")
    private LocalDate flightDate;

    @Schema(description = "航空公司")
    private String airline;

    @Schema(description = "航班号（精确查询）")
    private String flightNo;

    @Schema(description = "最低价格（筛选经济舱价格下限）")
    private BigDecimal minPrice;

    @Schema(description = "最高价格（筛选经济舱价格上限）")
    private BigDecimal maxPrice;

    @Schema(description = "返程日期（往返航班查询时使用）")
    private LocalDate returnDate;

    @Schema(description = "当前页码，默认1", defaultValue = "1")
    private Long current = 1L;

    @Schema(description = "每页大小，默认10", defaultValue = "10")
    private Long size = 10L;
}
