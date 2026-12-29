package com.yun.myproject.food;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

// 등록, 수정할 때 받는 값. 화면의 폼과 JSON API가 함께 쓴다.
// double이 아니라 Double인 이유: 칸을 비우면 null이 되고, @NotNull로 잡을 수 있다.
public record FoodRequest(
        @NotBlank(message = "음식 이름을 입력해 주세요.")
        @Size(max = 100, message = "이름은 100자까지 쓸 수 있습니다.")
        String name,

        @NotNull(message = "칼로리를 입력해 주세요.")
        @PositiveOrZero(message = "0 이상이어야 합니다.")
        Double calories,

        @NotNull(message = "탄수화물을 입력해 주세요.")
        @PositiveOrZero(message = "0 이상이어야 합니다.")
        Double carbs,

        @NotNull(message = "단백질을 입력해 주세요.")
        @PositiveOrZero(message = "0 이상이어야 합니다.")
        Double protein,

        @NotNull(message = "지방을 입력해 주세요.")
        @PositiveOrZero(message = "0 이상이어야 합니다.")
        Double fat) {

    // 등록 화면을 처음 열 때 쓰는 빈 폼
    public static FoodRequest empty() {
        return new FoodRequest("", null, null, null, null);
    }

    // 수정 화면에 기존 값을 채울 때 쓴다
    public static FoodRequest from(FoodResponse food) {
        return new FoodRequest(food.name(), food.calories(), food.carbs(), food.protein(), food.fat());
    }

    public Food toEntity() {
        return new Food(name, calories, carbs, protein, fat);
    }
}
