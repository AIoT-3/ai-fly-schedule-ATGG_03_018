package com.nhnacademy.flightmvc.client.dto;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FlyScheduleDtoTest {

    private FlyScheduleDto dto(String depTime, String arrTime) {
        return new FlyScheduleDto("아시아나항공", "제주", arrTime, "광주", depTime, "49800", "0", "OZ8143");
    }

    @Test
    void test1() {
        LocalDateTime result = dto("202606261300", "202606261355").convertDepPlandTime();
        assertThat(result).isEqualTo(LocalDateTime.of(2026, 6, 26, 13, 0));
    }

    @Test
    void test2() {
        LocalDateTime result = dto("202606261300", "202606261355").convertArrPlandTime();
        assertThat(result).isEqualTo(LocalDateTime.of(2026, 6, 26, 13, 55));
    }

    @Test
    void test3() {
        LocalDateTime result = dto("202606270000", "202606270050").convertDepPlandTime();
        assertThat(result).isEqualTo(LocalDateTime.of(2026, 6, 27, 0, 0));
    }

    @Test
    void test4() {
        LocalDateTime result = dto("202606270000", "202606270050").convertArrPlandTime();
        assertThat(result).isEqualTo(LocalDateTime.of(2026, 6, 27, 0, 50));
    }

    @Test
    void test5() {
        assertThatThrownBy(() -> dto("invalid", "202606261355").convertDepPlandTime())
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void test6() {
        assertThatThrownBy(() -> dto("202606261300", "invalid").convertArrPlandTime())
                .isInstanceOf(RuntimeException.class);
    }

    @Test
    void test7() {
        FlyScheduleDto dto = dto("202606261300", "202606261355");
        assertThat(dto.airlineName()).isEqualTo("아시아나항공");
        assertThat(dto.depAirportName()).isEqualTo("광주");
        assertThat(dto.arrAirportName()).isEqualTo("제주");
        assertThat(dto.vihicleId()).isEqualTo("OZ8143");
        assertThat(dto.economyCharge()).isEqualTo("49800");
        assertThat(dto.prestigeCharge()).isEqualTo("0");
    }
}
