package com.flightbooking.flight.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.flightbooking.common.entity.Flight;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

/**
 * 航班数据访问层
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Mapper
public interface FlightMapper extends BaseMapper<Flight> {

    /**
     * 扣减经济舱座位
     *
     * @param flightId 航班ID
     * @return 影响行数
     */
    @Update("UPDATE flight SET economy_remain = economy_remain - 1, update_time = NOW() " +
            "WHERE id = #{flightId} AND economy_remain > 0")
    int deductEconomySeat(@Param("flightId") Long flightId);

    /**
     * 扣减商务舱座位
     *
     * @param flightId 航班ID
     * @return 影响行数
     */
    @Update("UPDATE flight SET business_remain = business_remain - 1, update_time = NOW() " +
            "WHERE id = #{flightId} AND business_remain > 0")
    int deductBusinessSeat(@Param("flightId") Long flightId);

    /**
     * 扣减头等舱座位
     *
     * @param flightId 航班ID
     * @return 影响行数
     */
    @Update("UPDATE flight SET first_remain = first_remain - 1, update_time = NOW() " +
            "WHERE id = #{flightId} AND first_remain > 0")
    int deductFirstSeat(@Param("flightId") Long flightId);

    /**
     * 恢复经济舱座位
     *
     * @param flightId 航班ID
     * @return 影响行数
     */
    @Update("UPDATE flight SET economy_remain = economy_remain + 1, update_time = NOW() " +
            "WHERE id = #{flightId}")
    int restoreEconomySeat(@Param("flightId") Long flightId);

    /**
     * 恢复商务舱座位
     *
     * @param flightId 航班ID
     * @return 影响行数
     */
    @Update("UPDATE flight SET business_remain = business_remain + 1, update_time = NOW() " +
            "WHERE id = #{flightId}")
    int restoreBusinessSeat(@Param("flightId") Long flightId);

    /**
     * 恢复头等舱座位
     *
     * @param flightId 航班ID
     * @return 影响行数
     */
    @Update("UPDATE flight SET first_remain = first_remain + 1, update_time = NOW() " +
            "WHERE id = #{flightId}")
    int restoreFirstSeat(@Param("flightId") Long flightId);

    /**
     * 锁定经济舱座位
     *
     * @param flightId 航班ID
     * @return 影响行数
     */
    @Update("UPDATE flight SET economy_locked = IFNULL(economy_locked, 0) + 1, update_time = NOW() " +
            "WHERE id = #{flightId} AND (economy_remain - IFNULL(economy_locked, 0)) > 0")
    int lockEconomySeat(@Param("flightId") Long flightId);

    /**
     * 锁定商务舱座位
     *
     * @param flightId 航班ID
     * @return 影响行数
     */
    @Update("UPDATE flight SET business_locked = IFNULL(business_locked, 0) + 1, update_time = NOW() " +
            "WHERE id = #{flightId} AND (business_remain - IFNULL(business_locked, 0)) > 0")
    int lockBusinessSeat(@Param("flightId") Long flightId);

    /**
     * 锁定头等舱座位
     *
     * @param flightId 航班ID
     * @return 影响行数
     */
    @Update("UPDATE flight SET first_locked = IFNULL(first_locked, 0) + 1, update_time = NOW() " +
            "WHERE id = #{flightId} AND (first_remain - IFNULL(first_locked, 0)) > 0")
    int lockFirstSeat(@Param("flightId") Long flightId);

    /**
     * 解锁经济舱座位
     *
     * @param flightId 航班ID
     * @return 影响行数
     */
    @Update("UPDATE flight SET economy_locked = IFNULL(economy_locked, 0) - 1, update_time = NOW() " +
            "WHERE id = #{flightId} AND IFNULL(economy_locked, 0) > 0")
    int unlockEconomySeat(@Param("flightId") Long flightId);

    /**
     * 解锁商务舱座位
     *
     * @param flightId 航班ID
     * @return 影响行数
     */
    @Update("UPDATE flight SET business_locked = IFNULL(business_locked, 0) - 1, update_time = NOW() " +
            "WHERE id = #{flightId} AND IFNULL(business_locked, 0) > 0")
    int unlockBusinessSeat(@Param("flightId") Long flightId);

    /**
     * 解锁头等舱座位
     *
     * @param flightId 航班ID
     * @return 影响行数
     */
    @Update("UPDATE flight SET first_locked = IFNULL(first_locked, 0) - 1, update_time = NOW() " +
            "WHERE id = #{flightId} AND IFNULL(first_locked, 0) > 0")
    int unlockFirstSeat(@Param("flightId") Long flightId);
}
