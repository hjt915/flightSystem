package com.flightbooking.common.constant;

/**
 * 订单状态常量类
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
public class OrderStatusConstant {

    /**
     * 待支付
     */
    public static final Integer PENDING_PAY = 0;

    /**
     * 已支付
     */
    public static final Integer PAID = 1;

    /**
     * 已出票
     */
    public static final Integer TICKETED = 2;

    /**
     * 已取消
     */
    public static final Integer CANCELLED = 3;

    /**
     * 已退款
     */
    public static final Integer REFUNDED = 4;

    /**
     * 获取订单状态描述
     *
     * @param status 订单状态码
     * @return 订单状态描述
     */
    public static String getDesc(Integer status) {
        switch (status) {
            case 0:
                return "待支付";
            case 1:
                return "已支付";
            case 2:
                return "已出票";
            case 3:
                return "已取消";
            case 4:
                return "已退款";
            default:
                return "未知";
        }
    }
}
