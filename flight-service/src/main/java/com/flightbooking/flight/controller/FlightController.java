package com.flightbooking.flight.controller;

import com.flightbooking.common.dto.FlightQueryDTO;
import com.flightbooking.common.entity.Flight;
import com.flightbooking.common.result.PageResult;
import com.flightbooking.common.result.Result;
import com.flightbooking.common.vo.FlightVO;
import com.flightbooking.flight.scheduler.FlightDateScheduler;
import com.flightbooking.flight.service.FlightService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 航班管理控制器
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/flight")
@Api(tags = "航班管理接口")
@RequiredArgsConstructor
public class FlightController {

    private final FlightService flightService;
    
    @Autowired
    private FlightDateScheduler flightDateScheduler;

    /**
     * 分页查询航班
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    @PostMapping("/query")
    @ApiOperation("分页查询航班")
    public Result<PageResult<FlightVO>> queryFlights(@RequestBody FlightQueryDTO queryDTO) {
        PageResult<FlightVO> result = flightService.queryFlightPage(queryDTO);
        return Result.success(result);
    }

    /**
     * 根据ID查询航班
     *
     * @param id 航班ID
     * @return 航班详情
     */
    @GetMapping("/{id}")
    @ApiOperation("根据ID查询航班详情")
    public Result<FlightVO> getFlightById(
            @ApiParam("航班ID") @PathVariable Long id) {
        FlightVO flightVO = flightService.getFlightById(id);
        return Result.success(flightVO);
    }

    /**
     * 新增航班
     *
     * @param flight 航班信息
     * @return 操作结果
     */
    @PostMapping
    @ApiOperation("新增航班")
    public Result<Void> addFlight(@RequestBody @Validated Flight flight) {
        boolean success = flightService.addFlight(flight);
        return success ? Result.successMessage("新增航班成功") : Result.error("新增航班失败");
    }

    /**
     * 更新航班
     *
     * @param flight 航班信息
     * @return 操作结果
     */
    @PutMapping
    @ApiOperation("更新航班")
    public Result<Void> updateFlight(@RequestBody @Validated Flight flight) {
        boolean success = flightService.updateFlight(flight);
        return success ? Result.successMessage("更新航班成功") : Result.error("更新航班失败");
    }

    /**
     * 删除航班
     *
     * @param id 航班ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @ApiOperation("删除航班")
    public Result<Void> deleteFlight(
            @ApiParam("航班ID") @PathVariable Long id) {
        boolean success = flightService.deleteFlight(id);
        return success ? Result.successMessage("删除航班成功") : Result.error("删除航班失败");
    }

    /**
     * 扣减座位库存（内部调用）
     *
     * @param flightId  航班ID
     * @param seatClass 舱位等级
     * @return 操作结果
     */
    @PostMapping("/deductSeat")
    @ApiOperation("扣减座位库存（内部调用）")
    public Result<Boolean> deductSeat(
            @ApiParam("航班ID") @RequestParam Long flightId,
            @ApiParam("舱位等级") @RequestParam String seatClass) {
        boolean success = flightService.deductSeat(flightId, seatClass);
        return Result.success(success);
    }

    /**
     * 恢复座位库存（内部调用）
     *
     * @param flightId  航班ID
     * @param seatClass 舱位等级
     * @return 操作结果
     */
    @PostMapping("/restoreSeat")
    @ApiOperation("恢复座位库存（内部调用）")
    public Result<Boolean> restoreSeat(
            @ApiParam("航班ID") @RequestParam Long flightId,
            @ApiParam("舱位等级") @RequestParam String seatClass) {
        boolean success = flightService.restoreSeat(flightId, seatClass);
        return Result.success(success);
    }

    /**
     * 锁定座位（内部调用）
     *
     * @param flightId  航班ID
     * @param seatClass 舱位等级
     * @return 操作结果
     */
    @PostMapping("/lockSeat")
    @ApiOperation("锁定座位（内部调用）")
    public Result<Boolean> lockSeat(
            @ApiParam("航班ID") @RequestParam Long flightId,
            @ApiParam("舱位等级") @RequestParam String seatClass) {
        boolean success = flightService.lockSeat(flightId, seatClass);
        return Result.success(success);
    }

    /**
     * 解锁座位（内部调用）
     *
     * @param flightId  航班ID
     * @param seatClass 舱位等级
     * @return 操作结果
     */
    @PostMapping("/unlockSeat")
    @ApiOperation("解锁座位（内部调用）")
    public Result<Boolean> unlockSeat(
            @ApiParam("航班ID") @RequestParam Long flightId,
            @ApiParam("舱位等级") @RequestParam String seatClass) {
        boolean success = flightService.unlockSeat(flightId, seatClass);
        return Result.success(success);
    }

    /**
     * 查询所有航空公司
     *
     * @return 航空公司列表
     */
    @GetMapping("/airlines")
    @ApiOperation("查询所有航空公司")
    public Result<List<String>> getAllAirlines() {
        // 返回常用的航空公司列表
        List<String> airlines = Arrays.asList(
                "中国国际航空",
                "中国东方航空",
                "中国南方航空",
                "海南航空",
                "厦门航空",
                "四川航空",
                "深圳航空",
                "山东航空",
                "春秋航空"
        );
        return Result.success(airlines);
    }

    /**
     * 查询所有城市
     *
     * @return 城市列表
     */
    @GetMapping("/cities")
    @ApiOperation("查询所有城市")
    public Result<List<String>> getAllCities() {
        // 返回常用的城市列表
        List<String> cities = Arrays.asList(
                "北京",
                "上海",
                "广州",
                "深圳",
                "成都",
                "杭州",
                "武汉",
                "西安",
                "重庆",
                "南京",
                "天津",
                "苏州",
                "长沙",
                "郑州",
                "沈阳",
                "青岛",
                "宁波",
                "东莞",
                "厦门",
                "昆明"
        );
        return Result.success(cities);
    }
    
    /**
     * 手动触发航班日期更新（管理员功能）
     * 将已过期的航班更新为未来一个月的日期
     *
     * @return 操作结果
     */
    @PostMapping("/updateDates")
    @ApiOperation("手动触发航班日期更新（管理员功能）")
    public Result<String> updateFlightDates() {
        try {
            flightDateScheduler.updateFlightDates();
            return Result.success("航班日期更新任务已执行");
        } catch (Exception e) {
            return Result.error("航班日期更新失败：" + e.getMessage());
        }
    }
}
