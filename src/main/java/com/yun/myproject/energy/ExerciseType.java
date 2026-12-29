package com.yun.myproject.energy;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

// 운동 종류와 강도(MET). 2024 Compendium of Physical Activities의 보통 속도 기준 값이다.
@Getter
@RequiredArgsConstructor
public enum ExerciseType {
    WALKING("걷기", 3.8),
    SWIMMING("수영", 5.8),
    JOGGING("조깅", 7.5),
    CYCLING("자전거", 8.0);

    private final String label;
    private final double met;
}
