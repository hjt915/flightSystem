package com.flightbooking.common.constant;

/**
 * 舱位等级常量类
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
public class SeatClassConstant {

    /**
     * 经济舱
     */
    public static final String ECONOMY = "ECONOMY";

    /**
     * 商务舱
     */
    public static final String BUSINESS = "BUSINESS";

    /**
     * 头等舱
     */
    public static final String FIRST = "FIRST";

    /**
     * 获取舱位等级描述
     *
     * @param seatClass 舱位等级代码
     * @return 舱位等级描述
     */
    public static String getDesc(String seatClass) {
        switch (seatClass) {
            case ECONOMY:
                return "经济舱";
            case BUSINESS:
                return "商务舱";
            case FIRST:
                return "头等舱";
            default:
                return "未知";
        }
    }
}
