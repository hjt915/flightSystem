package com.flightbooking.flight.service.impl;

import com.flightbooking.flight.config.ExternalFlightApiConfig;
import com.flightbooking.flight.dto.ExternalFlightDTO;
import com.flightbooking.flight.service.ExternalFlightApiService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 模拟外部航班API服务
 * 用于演示和测试，实际使用时需要替换为真实的API调用
 *
 * @author FlightBooking Team
 * @since 1.0.0
 */
@Slf4j
@Service
@Primary  // 设置为默认注入的Bean（开发测试环境使用Mock数据）
public class MockExternalFlightApiService implements ExternalFlightApiService {

    @Autowired
    private ExternalFlightApiConfig apiConfig;

    private final Random random = new Random();

    @Override
    public List<ExternalFlightDTO> queryFlights(String departureCity, String arrivalCity, LocalDate flightDate) {
        log.info("从模拟API查询航班：{} -> {}, 日期：{}", departureCity, arrivalCity, flightDate);

        List<ExternalFlightDTO> flights = new ArrayList<>();

        // 模拟返回多个航班数据
        flights.add(createMockFlight("CA1501", "中国国际航空", departureCity, arrivalCity, 
                flightDate, "06:30", "08:45", "波音737-800", new BigDecimal("850.00")));
        
        flights.add(createMockFlight("MU5678", "中国东方航空", departureCity, arrivalCity, 
                flightDate, "09:00", "11:20", "空客A320", new BigDecimal("780.00")));
        
        flights.add(createMockFlight("CZ3102", "中国南方航空", departureCity, arrivalCity, 
                flightDate, "13:30", "15:50", "波音787-9", new BigDecimal("920.00")));
        
        flights.add(createMockFlight("HU7234", "海南航空", departureCity, arrivalCity, 
                flightDate, "16:00", "18:15", "空客A330", new BigDecimal("880.00")));
        
        flights.add(createMockFlight("3U8901", "四川航空", departureCity, arrivalCity, 
                flightDate, "19:30", "21:45", "空客A321", new BigDecimal("750.00")));

        log.info("模拟API返回 {} 个航班", flights.size());
        return flights;
    }

    @Override
    public ExternalFlightDTO getFlightDetail(String flightNo, LocalDate flightDate) {
        log.info("从模拟API查询航班详情：{}, 日期：{}", flightNo, flightDate);
        
        return createMockFlight(flightNo, "中国国际航空", "北京", "上海", 
                flightDate, "08:00", "10:15", "波音737-800", new BigDecimal("850.00"));
    }

    @Override
    public String getProviderType() {
        return "mock";
    }

    /**
     * 创建模拟航班数据
     */
    private ExternalFlightDTO createMockFlight(String flightNo, String airline, 
                                                String departureCity, String arrivalCity,
                                                LocalDate flightDate, String departureTime, 
                                                String arrivalTime, String aircraftType,
                                                BigDecimal basePrice) {
        ExternalFlightDTO flight = new ExternalFlightDTO();
        flight.setFlightNo(flightNo);
        flight.setAirline(airline);
        flight.setDepartureCity(departureCity);
        flight.setArrivalCity(arrivalCity);
        flight.setDepartureAirport(departureCity + "国际机场");
        flight.setArrivalAirport(arrivalCity + "国际机场");
        flight.setFlightDate(flightDate);
        flight.setDepartureTime(LocalTime.parse(departureTime + ":00"));
        flight.setArrivalTime(LocalTime.parse(arrivalTime + ":00"));
        flight.setAircraftType(aircraftType);
        
        // 随机生成价格和座位信息
        int priceVariation = random.nextInt(200) - 100; // -100 到 +100
        BigDecimal economyPrice = basePrice.add(new BigDecimal(priceVariation));
        
        flight.setEconomyPrice(economyPrice);
        flight.setBusinessPrice(economyPrice.multiply(new BigDecimal("2.0")));
        flight.setFirstPrice(economyPrice.multiply(new BigDecimal("3.5")));
        
        flight.setEconomySeats(150);
        flight.setBusinessSeats(20);
        flight.setFirstSeats(8);
        
        flight.setEconomyRemain(random.nextInt(80) + 20); // 20-100
        flight.setBusinessRemain(random.nextInt(15) + 5); // 5-20
        flight.setFirstRemain(random.nextInt(6) + 2); // 2-8
        
        flight.setStatus(1); // 正常
        
        return flight;
    }
}
