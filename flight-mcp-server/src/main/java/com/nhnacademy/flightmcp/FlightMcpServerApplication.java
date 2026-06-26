package com.nhnacademy.flightmcp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties
public class FlightMcpServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(FlightMcpServerApplication.class, args);
    }
}
