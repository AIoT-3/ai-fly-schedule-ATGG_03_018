package com.nhnacademy.flightmcp.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "fly")
@Data
public class FlyProperties {
    private String baseUrl;
    private String scheduleUrl;
    private String airportUrl;
    private String airlineUrl;
    private String serviceKey;
}
