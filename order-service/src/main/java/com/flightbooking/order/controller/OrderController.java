package com.flightbooking.order.controller;

import com.flightbooking.common.dto.OrderCreateDTO;
import com.flightbooking.common.result.PageResult;
import com.flightbooking.common.result.Result;
import com.flightbooking.common.vo.OrderVO;
import com.flightbooking.order.service.OrderService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 订单管理控制器
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/order")
@Api(tags = "订单管理接口")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * 创建订单
     *
     * @param createDTO 订单创建信息
     * @return 订单信息
     */
    @PostMapping("/create")
    @ApiOperation("创建订单")
    public Result<OrderVO> createOrder(@RequestBody @Validated OrderCreateDTO createDTO) {
        OrderVO orderVO = orderService.createOrder(createDTO);
        return Result.success("订单创建成功", orderVO);
    }

    /**
     * 分页查询订单
     *
     * @param status  订单状态
     * @param current 当前页
     * @param size    每页大小
     * @return 分页结果
     */
    @GetMapping("/list")
    @ApiOperation("分页查询订单")
    public Result<PageResult<OrderVO>> queryOrderPage(
            @ApiParam("订单状态：0-待支付，1-已支付，2-已出票，3-已取消，4-已退款")
            @RequestParam(required = false) Integer status,
            @ApiParam("当前页") @RequestParam(defaultValue = "1") Long current,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") Long size) {
        PageResult<OrderVO> result = orderService.queryOrderPage(status, current, size);
        return Result.success(result);
    }

    /**
     * 根据用户ID分页查询订单
     *
     * @param userId  用户ID
     * @param status  订单状态
     * @param current 当前页
     * @param size    每页大小
     * @return 分页结果
     */
    @GetMapping("/user/{userId}")
    @ApiOperation("根据用户ID查询订单")
    public Result<PageResult<OrderVO>> queryOrderByUserId(
            @ApiParam("用户ID") @PathVariable Long userId,
            @ApiParam("订单状态") @RequestParam(required = false) Integer status,
            @ApiParam("当前页") @RequestParam(defaultValue = "1") Long current,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") Long size) {
        PageResult<OrderVO> result = orderService.queryOrderPageByUserId(userId, status, current, size);
        return Result.success(result);
    }

    /**
     * 根据ID查询订单
     *
     * @param id 订单ID
     * @return 订单详情
     */
    @GetMapping("/{id}")
    @ApiOperation("根据ID查询订单详情")
    public Result<OrderVO> getOrderById(
            @ApiParam("订单ID") @PathVariable Long id) {
        OrderVO orderVO = orderService.getOrderById(id);
        return Result.success(orderVO);
    }

    /**
     * 支付订单
     *
     * @param id 订单ID
     * @return 操作结果
     */
    @PostMapping("/pay/{id}")
    @ApiOperation("支付订单")
    public Result<Void> payOrder(
            @ApiParam("订单ID") @PathVariable Long id) {
        boolean success = orderService.payOrder(id);
        return success ? Result.successMessage("支付成功") : Result.error("支付失败");
    }

    /**
     * 取消订单
     *
     * @param id 订单ID
     * @return 操作结果
     */
    @PostMapping("/cancel/{id}")
    @ApiOperation("取消订单")
    public Result<Void> cancelOrder(
            @ApiParam("订单ID") @PathVariable Long id) {
        boolean success = orderService.cancelOrder(id);
        return success ? Result.successMessage("取消订单成功") : Result.error("取消订单失败");
    }

    /**
     * 申请退票
     *
     * @param id 订单ID
     * @return 操作结果
     */
    @PostMapping("/refund/{id}")
    @ApiOperation("申请退票")
    public Result<Void> refundOrder(
            @ApiParam("订单ID") @PathVariable Long id) {
        boolean success = orderService.refundOrder(id);
        return success ? Result.successMessage("退票申请成功") : Result.error("退票申请失败");
    }

    /**
     * 删除订单
     *
     * @param id 订单ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @ApiOperation("删除订单")
    public Result<Void> deleteOrder(
            @ApiParam("订单ID") @PathVariable Long id) {
        boolean success = orderService.deleteOrder(id);
        return success ? Result.successMessage("删除订单成功") : Result.error("删除订单失败");
    }
}
