package com.flightbooking.order.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.flightbooking.common.constant.OrderStatusConstant;
import com.flightbooking.common.constant.SeatClassConstant;
import com.flightbooking.common.dto.OrderCreateDTO;
import com.flightbooking.common.entity.FlightOrder;
import com.flightbooking.common.entity.FlightPrice;
import com.flightbooking.common.entity.Passenger;
import com.flightbooking.common.exception.BusinessException;
import com.flightbooking.common.result.PageResult;
import com.flightbooking.common.result.Result;
import com.flightbooking.common.util.MD5Util;
import com.flightbooking.common.vo.FlightVO;
import com.flightbooking.common.vo.OrderVO;
import com.flightbooking.order.feign.FlightFeignClient;
import com.flightbooking.order.feign.PriceFeignClient;
import com.flightbooking.order.mapper.FlightOrderMapper;
import com.flightbooking.order.mapper.PassengerMapper;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 订单服务类
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService extends ServiceImpl<FlightOrderMapper, FlightOrder> {

    private final FlightFeignClient flightFeignClient;
    private final PriceFeignClient priceFeignClient;
    private final PassengerMapper passengerMapper;

    /**
     * 创建订单（使用Seata分布式事务）
     * 通过@GlobalTransactional注解，将锁定座位和创建订单放在同一个全局事务中
     * 如果任何步骤失败，所有操作都会自动回滚，包括已锁定的座位
     *
     * @param createDTO 订单创建信息
     * @return 订单VO
     */
    @GlobalTransactional(name = "flight-booking-create-order", rollbackFor = Exception.class)
    @Transactional(rollbackFor = Exception.class)
    public OrderVO createOrder(OrderCreateDTO createDTO) {
        // 1. 查询航班信息
        Result<FlightVO> flightResult = flightFeignClient.getFlightById(createDTO.getFlightId());
        if (!flightResult.isSuccess() || flightResult.getData() == null) {
            throw new BusinessException("航班不存在");
        }
        FlightVO flight = flightResult.getData();

        // 2. 检查航班状态
        if (flight.getStatus() != 1) {
            throw new BusinessException("该航班已取消或延误，无法预订");
        }

        // 3. 检查座位余量
        checkSeatAvailability(flight, createDTO.getSeatClass());

        // 4. 锁定座位（如果后续步骤失败，Seata会自动回滚此操作）
        Result<Boolean> lockResult = flightFeignClient.lockSeat(createDTO.getFlightId(), createDTO.getSeatClass());
        if (!lockResult.isSuccess() || !Boolean.TRUE.equals(lockResult.getData())) {
            throw new BusinessException("该舱位已售罄，请选择其他舱位");
        }

        // 5. 查询价格
        BigDecimal orderAmount;
        try {
            Result<FlightPrice> priceResult = priceFeignClient.getFlightPrice(
                    createDTO.getFlightId(), flight.getFlightDate());
            if (priceResult.isSuccess() && priceResult.getData() != null) {
                FlightPrice price = priceResult.getData();
                orderAmount = getSeatPrice(price, createDTO.getSeatClass());
            } else {
                // 使用航班经济舱价格作为基础价格
                orderAmount = flight.getEconomyPrice();
            }
        } catch (Exception e) {
            log.warn("查询价格失败，使用经济舱价格", e);
            orderAmount = flight.getEconomyPrice();
        }

        // 6. 保存乘客信息
        Passenger passenger = new Passenger();
        passenger.setName(createDTO.getPassengerName());
        passenger.setIdCard(createDTO.getPassengerIdCard());
        passenger.setPhone(createDTO.getPassengerPhone());
        passenger.setType(createDTO.getPassengerType());
        passenger.setCreateTime(LocalDateTime.now());
        passenger.setUpdateTime(LocalDateTime.now());
        passengerMapper.insert(passenger);

        // 7. 创建订单
        FlightOrder order = new FlightOrder();
        order.setOrderNo(MD5Util.generateOrderNo());
        order.setUserId(createDTO.getUserId()); // 关联用户ID
        order.setFlightId(flight.getId());
        order.setFlightNo(flight.getFlightNo());
        order.setAirline(flight.getAirline());
        order.setDepartureCity(flight.getDepartureCity());
        order.setArrivalCity(flight.getArrivalCity());
        order.setFlightDate(flight.getFlightDate());
        order.setDepartureTime(flight.getDepartureTime());
        order.setArrivalTime(flight.getArrivalTime());
        order.setSeatClass(createDTO.getSeatClass());
        order.setPassengerId(passenger.getId());
        order.setPassengerName(createDTO.getPassengerName());
        order.setPassengerIdCard(createDTO.getPassengerIdCard());
        order.setPassengerPhone(createDTO.getPassengerPhone());
        order.setAmount(orderAmount);
        order.setStatus(OrderStatusConstant.PENDING_PAY);
        order.setCreateTime(LocalDateTime.now());
        order.setUpdateTime(LocalDateTime.now());
        order.setRemark(createDTO.getRemark());

        this.save(order);

        log.info("订单创建成功：orderNo={}, xid=io.seata.core.context.RootContext.getXid()", order.getOrderNo());

        return convertToVO(order);
    }

    /**
     * 检查座位余量
     *
     * @param flight    航班信息
     * @param seatClass 舱位等级
     */
    private void checkSeatAvailability(FlightVO flight, String seatClass) {
        Integer remain;
        switch (seatClass.toUpperCase()) {
            case "ECONOMY":
                remain = flight.getEconomyRemain();
                break;
            case "BUSINESS":
                remain = flight.getBusinessRemain();
                break;
            case "FIRST":
                remain = flight.getFirstRemain();
                break;
            default:
                throw new BusinessException("无效的舱位等级");
        }

        if (remain == null || remain <= 0) {
            throw new BusinessException("该舱位已售罄，请选择其他舱位");
        }
    }

    /**
     * 获取舱位价格
     *
     * @param price     价格信息
     * @param seatClass 舱位等级
     * @return 价格
     */
    private BigDecimal getSeatPrice(FlightPrice price, String seatClass) {
        switch (seatClass.toUpperCase()) {
            case "ECONOMY":
                return price.getEconomyPrice();
            case "BUSINESS":
                return price.getBusinessPrice();
            case "FIRST":
                return price.getFirstPrice();
            default:
                return price.getEconomyPrice();
        }
    }

    /**
     * 分页查询订单
     *
     * @param status  订单状态
     * @param current 当前页
     * @param size    每页大小
     * @return 分页结果
     */
    public PageResult<OrderVO> queryOrderPage(Integer status, Long current, Long size) {
        LambdaQueryWrapper<FlightOrder> wrapper = new LambdaQueryWrapper<>();

        if (status != null) {
            wrapper.eq(FlightOrder::getStatus, status);
        }

        wrapper.orderByDesc(FlightOrder::getCreateTime);

        Page<FlightOrder> page = new Page<>(current, size);
        Page<FlightOrder> resultPage = this.page(page, wrapper);

        List<OrderVO> voList = resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.build(
                resultPage.getCurrent(),
                resultPage.getSize(),
                resultPage.getTotal(),
                resultPage.getPages(),
                voList,
                resultPage.getCurrent() < resultPage.getPages(),
                resultPage.getCurrent() > 1
        );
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
    public PageResult<OrderVO> queryOrderPageByUserId(Long userId, Integer status, Long current, Long size) {
        LambdaQueryWrapper<FlightOrder> wrapper = new LambdaQueryWrapper<>();

        // 必须传入用户ID
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        wrapper.eq(FlightOrder::getUserId, userId);

        // 可选：按状态筛选
        if (status != null) {
            wrapper.eq(FlightOrder::getStatus, status);
        }

        // 按创建时间倒序
        wrapper.orderByDesc(FlightOrder::getCreateTime);

        Page<FlightOrder> page = new Page<>(current, size);
        Page<FlightOrder> resultPage = this.page(page, wrapper);

        List<OrderVO> voList = resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return PageResult.build(
                resultPage.getCurrent(),
                resultPage.getSize(),
                resultPage.getTotal(),
                resultPage.getPages(),
                voList,
                resultPage.getCurrent() < resultPage.getPages(),
                resultPage.getCurrent() > 1
        );
    }

    /**
     * 根据ID查询订单
     *
     * @param id 订单ID
     * @return 订单VO
     */
    public OrderVO getOrderById(Long id) {
        FlightOrder order = this.getById(id);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        return convertToVO(order);
    }

    /**
     * 支付订单
     *
     * @param orderId 订单ID
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean payOrder(Long orderId) {
        FlightOrder order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        if (order.getStatus() != OrderStatusConstant.PENDING_PAY) {
            throw new BusinessException("订单状态不正确，无法支付");
        }

        // 扣减座位库存（从锁定状态转为实际扣减）
        Result<Boolean> deductResult = flightFeignClient.deductSeat(order.getFlightId(), order.getSeatClass());
        if (!deductResult.isSuccess() || !Boolean.TRUE.equals(deductResult.getData())) {
            throw new BusinessException("座位库存扣减失败");
        }

        // 解锁座位（减少锁定数量）
        Result<Boolean> unlockResult = flightFeignClient.unlockSeat(order.getFlightId(), order.getSeatClass());
        if (!unlockResult.isSuccess()) {
            log.warn("解锁座位失败，但不影响支付流程：orderId={}", orderId);
        }

        int result = baseMapper.updateStatusToPaid(orderId, LocalDateTime.now());
        if (result > 0) {
            log.info("订单支付成功：orderId={}", orderId);
            return true;
        }
        return false;
    }

    /**
     * 取消订单
     *
     * @param orderId 订单ID
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean cancelOrder(Long orderId) {
        FlightOrder order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        if (order.getStatus() != OrderStatusConstant.PENDING_PAY) {
            throw new BusinessException("只能取消待支付的订单");
        }

        // 解锁座位（减少锁定数量）
        try {
            flightFeignClient.unlockSeat(order.getFlightId(), order.getSeatClass());
        } catch (Exception e) {
            log.error("解锁座位失败", e);
        }

        int result = baseMapper.updateStatusToCancelled(orderId);
        if (result > 0) {
            log.info("订单取消成功：orderId={}", orderId);
            return true;
        }
        return false;
    }

    /**
     * 删除订单
     *
     * @param orderId 订单ID
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteOrder(Long orderId) {
        FlightOrder order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        // 如果订单是待支付状态，先解锁座位
        if (order.getStatus() == OrderStatusConstant.PENDING_PAY) {
            try {
                flightFeignClient.unlockSeat(order.getFlightId(), order.getSeatClass());
            } catch (Exception e) {
                log.error("解锁座位失败", e);
            }
        }

        return this.removeById(orderId);
    }

    /**
     * 申请退票（已支付订单）
     * 将订单状态改为已退款，并恢复座位
     *
     * @param orderId 订单ID
     * @return 是否成功
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean refundOrder(Long orderId) {
        FlightOrder order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        // 只有已支付或已出票的订单才能申请退票
        if (order.getStatus() != OrderStatusConstant.PAID && order.getStatus() != OrderStatusConstant.TICKETED) {
            throw new BusinessException("只有已支付或已出票的订单才能申请退票");
        }

        // 恢复座位库存
        try {
            flightFeignClient.restoreSeat(order.getFlightId(), order.getSeatClass());
            log.info("座位库存恢复成功：orderId={}, flightId={}, seatClass={}", 
                    orderId, order.getFlightId(), order.getSeatClass());
        } catch (Exception e) {
            log.error("恢复座位库存失败", e);
            throw new BusinessException("退票失败，座位库存恢复失败");
        }

        // 更新订单状态为已退款
        int result = baseMapper.updateStatusToRefunded(orderId, LocalDateTime.now());
        if (result > 0) {
            log.info("退票申请成功：orderId={}", orderId);
            return true;
        }
        return false;
    }

    /**
     * 转换为VO
     *
     * @param order 订单实体
     * @return 订单VO
     */
    private OrderVO convertToVO(FlightOrder order) {
        OrderVO vo = new OrderVO();
        BeanUtils.copyProperties(order, vo);

        // 设置舱位等级描述
        vo.setSeatClassDesc(SeatClassConstant.getDesc(order.getSeatClass()));

        // 设置订单状态描述
        vo.setStatusDesc(OrderStatusConstant.getDesc(order.getStatus()));

        return vo;
    }
}
