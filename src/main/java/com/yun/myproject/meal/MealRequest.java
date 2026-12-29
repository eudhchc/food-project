package com.yun.myproject.meal;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;
import java.util.List;

public record MealRequest(
        @NotNull(message = "끼니를 골라 주세요.")
        MealType mealType,

        @NotNull(message = "먹은 시각을 입력해 주세요.")
        @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
        LocalDateTime eatenAt,

        // @Valid가 있어야 목록 안의 MealItemRequest도 검사한다
        @NotEmpty(message = "음식을 하나 이상 추가해 주세요.")
        List<@Valid MealItemRequest> items) {

    // 기록 화면을 처음 열 때 쓰는 폼. 음식 한 줄을 미리 보여 준다.
    public static MealRequest empty(MealType mealType, LocalDateTime eatenAt) {
        return new MealRequest(mealType, eatenAt, List.of(new MealItemRequest(null, 1.0)));
    }

    // 수정 화면에 기존 값을 채울 때 쓴다
    public static MealRequest from(MealResponse meal) {
        List<MealItemRequest> items = meal.items().stream()
                .map(item -> new MealItemRequest(item.foodId(), item.quantity()))
                .toList();
        return new MealRequest(meal.mealType(), meal.eatenAt(), items);
    }
}
