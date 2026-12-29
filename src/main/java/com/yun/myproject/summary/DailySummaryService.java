package com.yun.myproject.summary;

import com.yun.myproject.energy.EnergyCalculator;
import com.yun.myproject.energy.ExerciseType;
import com.yun.myproject.meal.MealItemResponse;
import com.yun.myproject.meal.MealResponse;
import com.yun.myproject.meal.MealService;
import com.yun.myproject.member.Member;
import com.yun.myproject.member.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

// 이 앱의 핵심: 하루 섭취 칼로리를 더하고, 목표를 넘은 만큼 운동 시간으로 바꾼다
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DailySummaryService {

    private final MemberService memberService;
    private final MealService mealService;

    public DailySummaryResponse getSummary(Long memberId, LocalDate date) {
        Member member = memberService.find(memberId);

        // 1. 그날 먹은 음식을 모두 모은다
        List<MealResponse> meals = mealService.getDaily(memberId, date);
        List<MealItemResponse> items = meals.stream()
                .flatMap(meal -> meal.items().stream())
                .toList();
        double intake = items.stream().mapToDouble(MealItemResponse::calories).sum();

        // 2. BMR → TDEE → 목표 칼로리
        double bmr = EnergyCalculator.calculateBmr(
                member.getGender(), member.getWeight(), member.getHeight(), member.ageOn(date));
        double tdee = EnergyCalculator.calculateTdee(bmr, member.getActivityLevel());
        double target = EnergyCalculator.calculateTargetCalories(tdee, member.getGoalType());

        // 3. 초과 칼로리. 목표보다 적게 먹었으면 음수가 아니라 0
        double excess = Math.max(0, intake - target);

        // 4. 운동마다 필요한 시간. 모자라지 않게 올림한다
        List<ExerciseResponse> exercises = Arrays.stream(ExerciseType.values())
                .map(type -> new ExerciseResponse(type.getLabel(), (long) Math.ceil(
                        EnergyCalculator.calculateExerciseMinutes(excess, type.getMet(), member.getWeight()))))
                .toList();

        return new DailySummaryResponse(date, intake,
                items.stream().mapToDouble(MealItemResponse::carbs).sum(),
                items.stream().mapToDouble(MealItemResponse::protein).sum(),
                items.stream().mapToDouble(MealItemResponse::fat).sum(),
                bmr, tdee, target, excess, exercises, meals);
    }
}
