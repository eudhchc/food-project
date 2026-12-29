package com.yun.myproject.member;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum GoalType {
    LOSE("감량"),
    MAINTAIN("유지"),
    GAIN("증량");

    private final String label;
}
