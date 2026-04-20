package com.flightbooking.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.flightbooking.common.entity.FlightOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;

/**
 * 订单数据访问层
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Mapper
public interface FlightOrderMapper extends BaseMapper<FlightOrder> {

    /**
     * 更新订单状态为已支付
     *
     * @param orderId 订单ID
     * @param payTime 支付时间
     * @return 影响行数
     */
    @Update("UPDATE flight_order SET status = 1, pay_time = #{payTime}, update_time = NOW() " +
            "WHERE id = #{orderId} AND status = 0")
    int updateStatusToPaid(@Param("orderId") Long orderId, @Param("payTime") LocalDateTime payTime);

    /**
     * 更新订单状态为已取消
     *
     * @param orderId 订单ID
     * @return 影响行数
     */
    @Update("UPDATE flight_order SET status = 3, update_time = NOW() " +
            "WHERE id = #{orderId} AND status = 0")
    int updateStatusToCancelled(@Param("orderId") Long orderId);

    /**
     * 更新订单状态为已退款
     *
     * @param orderId   订单ID
     * @param refundTime 退款时间
     * @return 影响行数
     */
    @Update("UPDATE flight_order SET status = 4, update_time = NOW() " +
            "WHERE id = #{orderId} AND status IN (1, 2)")
    int updateStatusToRefunded(@Param("orderId") Long orderId, @Param("refundTime") LocalDateTime refundTime);

    /**
     * 根据订单号查询订单
     *
     * @param orderNo 订单号
     * @return 订单信息
     */
    @Select("SELECT * FROM flight_order WHERE order_no = #{orderNo}")
    FlightOrder selectByOrderNo(@Param("orderNo") String orderNo);
}
