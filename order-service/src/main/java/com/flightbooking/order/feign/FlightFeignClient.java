package com.flightbooking.order.feign;

import com.flightbooking.common.result.Result;
import com.flightbooking.common.vo.FlightVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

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

    /**
     * 扣减座位库存
     *
     * @param flightId  航班ID
     * @param seatClass 舱位等级
     * @return 操作结果
     */
    @PostMapping("/flight/deductSeat")
    Result<Boolean> deductSeat(@RequestParam("flightId") Long flightId,
                               @RequestParam("seatClass") String seatClass);

    /**
     * 恢复座位库存
     *
     * @param flightId  航班ID
     * @param seatClass 舱位等级
     * @return 操作结果
     */
    @PostMapping("/flight/restoreSeat")
    Result<Boolean> restoreSeat(@RequestParam("flightId") Long flightId,
                                @RequestParam("seatClass") String seatClass);

    /**
     * 锁定座位
     *
     * @param flightId  航班ID
     * @param seatClass 舱位等级
     * @return 操作结果
     */
    @PostMapping("/flight/lockSeat")
    Result<Boolean> lockSeat(@RequestParam("flightId") Long flightId,
                             @RequestParam("seatClass") String seatClass);

    /**
     * 解锁座位
     *
     * @param flightId  航班ID
     * @param seatClass 舱位等级
     * @return 操作结果
     */
    @PostMapping("/flight/unlockSeat")
    Result<Boolean> unlockSeat(@RequestParam("flightId") Long flightId,
                               @RequestParam("seatClass") String seatClass);
}
