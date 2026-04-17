package com.flightbooking.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.flightbooking.common.entity.Passenger;
import org.apache.ibatis.annotations.Mapper;

/**
 * 乘客数据访问层
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Mapper
public interface PassengerMapper extends BaseMapper<Passenger> {
}
