package com.flightbooking.price.feign;

import com.flightbooking.common.result.Result;
import com.flightbooking.common.vo.FlightVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * 航班服务Feign客户端
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@FeignClient(name = "flight-service")
public interface FlightFeignClient {

    /**
     * 根据ID查询航班
     *
     * @param id 航班ID
     * @return 航班信息
     */
    @GetMapping("/flight/{id}")
    Result<FlightVO> getFlightById(@PathVariable("id") Long id);
}
