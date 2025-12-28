package com.asg.hb.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum PeriodStatus {
    OPEN("Open"),
    CLOSED("Closed"),
    LOCKED("Locked");

    private final String displayName;
}
