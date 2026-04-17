package com.flightbooking.common.constant;

/**
 * 航班状态常量类
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
public class FlightStatusConstant {

    /**
     * 取消
     */
    public static final Integer CANCELLED = 0;

    /**
     * 正常
     */
    public static final Integer NORMAL = 1;

    /**
     * 延误
     */
    public static final Integer DELAYED = 2;

    /**
     * 获取航班状态描述
     *
     * @param status 航班状态码
     * @return 航班状态描述
     */
    public static String getDesc(Integer status) {
        switch (status) {
            case 0:
                return "已取消";
            case 1:
                return "正常";
            case 2:
                return "延误";
            default:
                return "未知";
        }
    }
}
