package com.nhnacademy.flightmvc.common;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AirportConstantsTest {

    @Test
    void test1() {
        assertThat(AirportConstants.AIRPORT_MAP)
                .containsEntry("김포", "NAARKSS")
                .containsEntry("제주", "NAARKPC")
                .containsEntry("인천", "NAARKSI")
                .containsEntry("김해", "NAARKPK")
                .containsEntry("광주", "NAARKJJ");
    }

    @Test
    void test2() {
        assertThat(AirportConstants.AIRPORT_MAP.get("부산"))
                .isEqualTo(AirportConstants.AIRPORT_MAP.get("김해"));
    }

    @Test
    void test3() {
        assertThat(AirportConstants.AIRPORT_CODE_TEXT)
                .contains("김포=NAARKSS")
                .contains("제주=NAARKPC")
                .contains("인천=NAARKSI");
    }

    @Test
    void test4() {
        long commaCount = AirportConstants.AIRPORT_CODE_TEXT.chars()
                .filter(c -> c == ',')
                .count();
        assertThat(commaCount).isEqualTo(AirportConstants.AIRPORT_MAP.size() - 1);
    }

    @Test
    void test5() {
        assertThat(AirportConstants.AIRPORT_MAP).hasSize(16);
    }
}
