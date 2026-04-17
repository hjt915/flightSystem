package com.flightbooking.order.feign;

import com.flightbooking.common.entity.FlightPrice;
import com.flightbooking.common.result.Result;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

/**
 * 价格服务Feign客户端
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@FeignClient(name = "price-service")
public interface PriceFeignClient {

    /**
     * 查询航班价格
     *
     * @param flightId 航班ID
     * @param date     日期
     * @return 价格信息
     */
    @GetMapping("/price/getPrice")
    Result<FlightPrice> getFlightPrice(@RequestParam("flightId") Long flightId,
                                       @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date);
}
