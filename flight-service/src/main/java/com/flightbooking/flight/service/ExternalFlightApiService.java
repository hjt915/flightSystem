package com.flightbooking.flight.service;

import com.flightbooking.flight.dto.ExternalFlightDTO;

import java.time.LocalDate;
import java.util.List;

/**
 * 外部航班API服务接口
 * 定义获取外部航班数据的标准方法
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
public interface ExternalFlightApiService {

    /**
     * 查询航班列表
     *
     * @param departureCity 出发城市
     * @param arrivalCity 到达城市
     * @param flightDate 航班日期
     * @return 航班列表
     */
    List<ExternalFlightDTO> queryFlights(String departureCity, String arrivalCity, LocalDate flightDate);

    /**
     * 根据航班号查询航班详情
     *
     * @param flightNo 航班号
     * @param flightDate 航班日期
     * @return 航班信息
     */
    ExternalFlightDTO getFlightDetail(String flightNo, LocalDate flightDate);

    /**
     * 获取数据源类型
     *
     * @return 数据源类型标识
     */
    String getProviderType();
}
