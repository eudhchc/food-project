package com.yun.myproject.member;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ActivityLevel {
    LOW("거의 앉아서 생활", 1.2),
    MODERATE("주 3~5회 운동", 1.55),
    HIGH("거의 매일 운동", 1.725);

    private final String label;
    private final double factor; // 활동 계수
}
