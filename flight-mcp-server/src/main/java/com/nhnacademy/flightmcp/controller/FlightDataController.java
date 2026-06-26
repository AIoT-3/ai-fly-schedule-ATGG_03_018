package com.nhnacademy.flightmcp.controller;

import com.nhnacademy.flightmcp.client.FlyClient;
import com.nhnacademy.flightmcp.client.dto.AirLineDto;
import com.nhnacademy.flightmcp.client.dto.AirPortDto;
import com.nhnacademy.flightmcp.client.dto.FlyScheduleDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class FlightDataController {

    private final FlyClient flyClient;

    @GetMapping("/airports")
    public List<AirPortDto> getAirports() {
        return flyClient.getAirportList();
    }

    @GetMapping("/airlines")
    public List<AirLineDto> getAirlines() {
        return flyClient.getAirLineList();
    }

    @GetMapping("/flights")
    public List<FlyScheduleDto> getFlights(
            @RequestParam String depAirportId,
            @RequestParam String arrAirportId,
            @RequestParam String depPlandTime) {
        return flyClient.getFlyScheduleList(depAirportId, arrAirportId, depPlandTime);
    }
}