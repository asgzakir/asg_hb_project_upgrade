package com.asg.hb.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.time.Month;

@Getter
@RequiredArgsConstructor
public enum PeriodNumber {
    JANUARY(1, "January"),
    FEBRUARY(2, "February"),
    MARCH(3, "March"),
    APRIL(4, "April"),
    MAY(5, "May"),
    JUNE(6, "June"),
    JULY(7, "July"),
    AUGUST(8, "August"),
    SEPTEMBER(9, "September"),
    OCTOBER(10, "October"),
    NOVEMBER(11, "November"),
    DECEMBER(12, "December");

    private final int number;
    private final String name;

    public static PeriodNumber of(int number) {
        for (PeriodNumber p : values()) {
            if (p.number == number) return p;
        }
        throw new IllegalArgumentException("Invalid period number: " + number);
    }

    public Month toJavaMonth() {
        return Month.of(number);
    }
}
