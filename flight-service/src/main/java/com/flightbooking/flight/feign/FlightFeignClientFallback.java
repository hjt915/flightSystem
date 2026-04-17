package com.flightbooking.flight.feign;

import com.flightbooking.common.result.Result;
import com.flightbooking.common.vo.FlightVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 航班服务Feign客户端降级处理
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Slf4j
@Component
public class FlightFeignClientFallback implements FlightFeignClient {

    @Override
    public Result<FlightVO> getFlightById(Long id) {
        log.error("调用航班服务失败，服务降级处理，flightId: {}", id);
        return Result.error("航班服务暂时不可用，请稍后重试");
    }

    @Override
    public Result<Boolean> deductSeat(Long flightId, String seatClass) {
        log.error("调用航班服务失败，服务降级处理，flightId: {}, seatClass: {}", flightId, seatClass);
        return Result.error("航班服务暂时不可用，请稍后重试");
    }

    @Override
    public Result<Boolean> restoreSeat(Long flightId, String seatClass) {
        log.error("调用航班服务失败，服务降级处理，flightId: {}, seatClass: {}", flightId, seatClass);
        return Result.error("航班服务暂时不可用，请稍后重试");
    }
}
