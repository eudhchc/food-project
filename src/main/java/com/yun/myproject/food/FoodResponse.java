package com.yun.myproject.food;

// 화면이나 API로 내보내는 값. 엔티티를 그대로 내보내지 않는다.
public record FoodResponse(Long id, String name, double calories,
                           double carbs, double protein, double fat) {

    public static FoodResponse from(Food food) {
        return new FoodResponse(food.getId(), food.getName(), food.getCalories(),
                food.getCarbs(), food.getProtein(), food.getFat());
    }
}
