package com.yun.myproject.meal;

import java.time.LocalDateTime;
import java.util.List;

public record MealResponse(Long id, MealType mealType, LocalDateTime eatenAt,
                           List<MealItemResponse> items, double totalCalories) {

    public static MealResponse from(Meal meal) {
        List<MealItemResponse> items = meal.getItems().stream()
                .map(MealItemResponse::from)
                .toList();
        double total = items.stream().mapToDouble(MealItemResponse::calories).sum();
        return new MealResponse(meal.getId(), meal.getMealType(), meal.getEatenAt(), items, total);
    }
}
