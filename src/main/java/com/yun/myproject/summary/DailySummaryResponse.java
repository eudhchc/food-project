package com.yun.myproject.summary;

import com.yun.myproject.meal.MealResponse;
import com.yun.myproject.meal.MealType;

import java.time.LocalDate;
import java.util.List;

public record DailySummaryResponse(LocalDate date,
                                   double intake, double carbs, double protein, double fat,
                                   double bmr, double tdee, double target, double excess,
                                   List<ExerciseResponse> exercises,
                                   List<MealResponse> meals) {

    // 목표까지 남은 칼로리. 이미 넘었으면 0
    public double remaining() {
        return Math.max(0, target - intake);
    }

    // 식판 한 칸에 보여 줄 끼니만 고른다
    public List<MealResponse> mealsOf(MealType type) {
        return meals.stream().filter(meal -> meal.mealType() == type).toList();
    }

    // 접시 그래프가 채워지는 정도(0~100%)
    public long percent() {
        return target <= 0 ? 100 : Math.min(100, Math.round(intake / target * 100));
    }
}
