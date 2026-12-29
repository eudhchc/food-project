package com.yun.myproject.energy;

import com.yun.myproject.member.ActivityLevel;
import com.yun.myproject.member.Gender;
import com.yun.myproject.member.GoalType;

public class EnergyCalculator {

    private static final double GOAL_ADJUSTMENT = 500;

    public static double calculateBmr(Gender gender, double weightKg, double heightCm, int age) {
        double base = 10 * weightKg + 6.25 * heightCm - 5 * age;

        if (gender == Gender.MALE) {
            return base + 5;
        }
        return base - 161;
    }

    public static double calculateTdee(double bmr, ActivityLevel level) {
        return bmr * level.getFactor();
    }

    public static double calculateTargetCalories(double tdee, GoalType goalType) {
        return switch (goalType) {
            case LOSE -> tdee - GOAL_ADJUSTMENT;
            case MAINTAIN -> tdee;
            case GAIN -> tdee + GOAL_ADJUSTMENT;
        };
    }

    public static double calculateExerciseMinutes(double excessKcal, double met, double weightKg) {
        double kcalPerMin = met * 3.5 * weightKg / 200;
        return excessKcal / kcalPerMin;
    }
}