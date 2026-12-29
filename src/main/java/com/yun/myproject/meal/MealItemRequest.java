package com.yun.myproject.meal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record MealItemRequest(
        @NotNull(message = "음식을 골라 주세요.")
        Long foodId,

        @NotNull(message = "먹은 양을 입력해 주세요.")
        @Positive(message = "먹은 양은 0보다 커야 합니다.")
        @DecimalMax(value = "100", message = "먹은 양은 100인분 이하여야 합니다.")
        Double quantity) {
}
