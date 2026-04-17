package com.flightbooking.price.controller;

import com.flightbooking.common.entity.FlightPrice;
import com.flightbooking.common.result.PageResult;
import com.flightbooking.common.result.Result;
import com.flightbooking.price.service.PriceService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 价格管理控制器
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@RestController
@RequestMapping("/price")
@Api(tags = "价格管理接口")
@RequiredArgsConstructor
public class PriceController {

    private final PriceService priceService;

    /**
     * 查询航班价格
     *
     * @param flightId 航班ID
     * @param date     日期
     * @return 价格信息
     */
    @GetMapping("/getPrice")
    @ApiOperation("查询航班价格")
    public Result<FlightPrice> getFlightPrice(
            @ApiParam("航班ID") @RequestParam Long flightId,
            @ApiParam("日期") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        FlightPrice price = priceService.getFlightPrice(flightId, date);
        return Result.success(price);
    }

    /**
     * 分页查询价格列表
     *
     * @param flightId 航班ID
     * @param current  当前页
     * @param size     每页大小
     * @return 分页结果
     */
    @GetMapping("/list")
    @ApiOperation("分页查询价格列表")
    public Result<PageResult<FlightPrice>> queryPricePage(
            @ApiParam("航班ID") @RequestParam(required = false) Long flightId,
            @ApiParam("当前页") @RequestParam(defaultValue = "1") Long current,
            @ApiParam("每页大小") @RequestParam(defaultValue = "10") Long size) {
        PageResult<FlightPrice> result = priceService.queryPricePage(flightId, current, size);
        return Result.success(result);
    }

    /**
     * 新增或更新价格配置
     *
     * @param price 价格信息
     * @return 操作结果
     */
    @PostMapping
    @ApiOperation("新增或更新价格配置")
    public Result<Void> saveOrUpdatePrice(@RequestBody @Validated FlightPrice price) {
        boolean success = priceService.saveOrUpdatePrice(price);
        return success ? Result.successMessage("保存价格配置成功") : Result.error("保存价格配置失败");
    }

    /**
     * 删除价格配置
     *
     * @param id 价格ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @ApiOperation("删除价格配置")
    public Result<Void> deletePrice(
            @ApiParam("价格ID") @PathVariable Long id) {
        boolean success = priceService.deletePrice(id);
        return success ? Result.successMessage("删除价格配置成功") : Result.error("删除价格配置失败");
    }

    /**
     * 批量设置价格
     *
     * @param flightId         航班ID
     * @param startDate        开始日期
     * @param endDate          结束日期
     * @param economyDiscount  经济舱折扣
     * @param businessDiscount 商务舱折扣
     * @param firstDiscount    头等舱折扣
     * @return 操作结果
     */
    @PostMapping("/batchSet")
    @ApiOperation("批量设置价格")
    public Result<Void> batchSetPrice(
            @ApiParam("航班ID") @RequestParam Long flightId,
            @ApiParam("开始日期") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @ApiParam("结束日期") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @ApiParam("经济舱折扣") @RequestParam(defaultValue = "1.0") BigDecimal economyDiscount,
            @ApiParam("商务舱折扣") @RequestParam(defaultValue = "1.0") BigDecimal businessDiscount,
            @ApiParam("头等舱折扣") @RequestParam(defaultValue = "1.0") BigDecimal firstDiscount) {
        boolean success = priceService.batchSetPrice(flightId, startDate, endDate,
                economyDiscount, businessDiscount, firstDiscount);
        return success ? Result.successMessage("批量设置价格成功") : Result.error("批量设置价格失败");
    }
}
