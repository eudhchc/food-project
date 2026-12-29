package com.yun.myproject.meal;

import com.yun.myproject.common.NotFoundException;
import com.yun.myproject.food.Food;
import com.yun.myproject.food.FoodRepository;
import com.yun.myproject.member.Member;
import com.yun.myproject.member.MemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MealService {

    private final MealRepository mealRepository;
    private final FoodRepository foodRepository;
    private final MemberService memberService;

    // 음식 하나라도 없으면 예외가 나고 끼니 전체가 저장되지 않는다(롤백)
    @Transactional
    public MealResponse create(Long memberId, MealRequest request) {
        Member member = memberService.find(memberId);
        Meal meal = new Meal(member, request.mealType(), request.eatenAt());

        addItems(meal, request.items());
        return MealResponse.from(mealRepository.save(meal)); // cascade로 MealItem도 저장된다
    }

    public MealResponse get(Long memberId, Long mealId) {
        return MealResponse.from(find(memberId, mealId));
    }

    public List<MealResponse> getDaily(Long memberId, LocalDate date) {
        memberService.find(memberId); // 없는 회원이면 빈 목록이 아니라 404
        return mealRepository.findInPeriod(memberId, date.atStartOfDay(), date.plusDays(1).atStartOfDay())
                .stream()
                .map(MealResponse::from)
                .toList();
    }

    // 음식 목록은 비우고 새로 담는다. 바뀐 내용은 변경 감지로 저장된다.
    @Transactional
    public MealResponse update(Long memberId, Long mealId, MealRequest request) {
        Meal meal = find(memberId, mealId);
        meal.update(request.mealType(), request.eatenAt());
        meal.clearItems();
        addItems(meal, request.items());
        return MealResponse.from(meal);
    }

    @Transactional
    public void delete(Long memberId, Long mealId) {
        mealRepository.delete(find(memberId, mealId));
    }

    private void addItems(Meal meal, List<MealItemRequest> items) {
        for (MealItemRequest item : items) {
            Food food = foodRepository.findById(item.foodId())
                    .orElseThrow(() -> new NotFoundException("음식을 찾을 수 없습니다. id=" + item.foodId()));
            meal.addItem(food, item.quantity());
        }
    }

    private Meal find(Long memberId, Long mealId) {
        return mealRepository.findByIdAndMemberId(mealId, memberId)
                .orElseThrow(() -> new NotFoundException("식사 기록을 찾을 수 없습니다. id=" + mealId));
    }
}
