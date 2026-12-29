package com.yun.myproject.energy;

import com.yun.myproject.member.ActivityLevel;
import com.yun.myproject.member.Gender;
import com.yun.myproject.member.GoalType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EnergyCalculatorTest {

    @Test
    void 남성_BMR_계산() {
        assertEquals(1673.75, EnergyCalculator.calculateBmr(Gender.MALE, 70, 175, 25), 0.01);
    }

    @Test
    void 여성_BMR_계산() {
        assertEquals(1507.75, EnergyCalculator.calculateBmr(Gender.FEMALE, 70, 175, 25), 0.01);
    }

    @Test
    void TDEE_계산() {
        assertEquals(2594.3125, EnergyCalculator.calculateTdee(1673.75, ActivityLevel.MODERATE), 0.01);
    }

    @Test
    void 감량_목표_칼로리() {
        assertEquals(2000, EnergyCalculator.calculateTargetCalories(2500, GoalType.LOSE), 0.01);
    }

    @Test
    void 초과_칼로리_운동_시간() {
        assertEquals(50, EnergyCalculator.calculateExerciseMinutes(490, 8, 70), 0.01);
    }
}
