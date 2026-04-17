package com.flightbooking.price.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.flightbooking.common.entity.FlightPrice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDate;

/**
 * 机票价格数据访问层
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Mapper
public interface FlightPriceMapper extends BaseMapper<FlightPrice> {

    /**
     * 根据航班ID和日期查询价格
     *
     * @param flightId      航班ID
     * @param effectiveDate 生效日期
     * @return 价格信息
     */
    @Select("SELECT * FROM flight_price WHERE flight_id = #{flightId} AND effective_date = #{effectiveDate} LIMIT 1")
    FlightPrice selectByFlightIdAndDate(@Param("flightId") Long flightId,
                                        @Param("effectiveDate") LocalDate effectiveDate);
}
