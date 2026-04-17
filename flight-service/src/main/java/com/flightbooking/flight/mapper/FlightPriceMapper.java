package com.flightbooking.flight.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.flightbooking.common.entity.FlightPrice;
import org.apache.ibatis.annotations.Mapper;

/**
 * 航班价格Mapper接口
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Mapper
public interface FlightPriceMapper extends BaseMapper<FlightPrice> {
}
