package com.flightbooking.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 省份城市机场DTO
 * 用于支持省份-城市-机场的级联选择
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "省份信息")
public class ProvinceDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    @Schema(description = "省份名称")
    private String provinceName;

    @Schema(description = "城市列表")
    private List<CityDTO> cities;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "城市信息")
    public static class CityDTO implements Serializable {

        private static final long serialVersionUID = 1L;

        @Schema(description = "城市名称")
        private String cityName;

        @Schema(description = "机场列表")
        private List<AirportDTO> airports;

        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        @Schema(description = "机场信息")
        public static class AirportDTO implements Serializable {

            private static final long serialVersionUID = 1L;

            @Schema(description = "机场名称")
            private String airportName;

            @Schema(description = "机场代码")
            private String airportCode;
        }
    }
}
