package com.nhnacademy.flightmvc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * flight-mvc 애플리케이션 진입점.
 *
 * <p>Spring AI MCP 클라이언트와 Thymeleaf 기반 웹 UI를 포함하는
 * 국내 항공편 자연어 검색 웹 애플리케이션이다.
 */
@SpringBootApplication
public class FlightMvcApplication {

    public static void main(String[] args) {
        SpringApplication.run(FlightMvcApplication.class, args);
    }

}
