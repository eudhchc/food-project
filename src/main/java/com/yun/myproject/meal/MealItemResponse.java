package com.yun.myproject.meal;

import com.yun.myproject.food.Food;

// 영양 정보는 1회 제공량 × 먹은 양으로 계산한 값이다
public record MealItemResponse(Long foodId, String foodName, double quantity, double calories,
                               double carbs, double protein, double fat) {

    public static MealItemResponse from(MealItem item) {
        Food food = item.getFood();
        double quantity = item.getQuantity();
        return new MealItemResponse(food.getId(), food.getName(), quantity,
                food.getCalories() * quantity,
                food.getCarbs() * quantity,
                food.getProtein() * quantity,
                food.getFat() * quantity);
    }
}
