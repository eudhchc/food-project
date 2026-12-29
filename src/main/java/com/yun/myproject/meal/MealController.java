package com.yun.myproject.meal;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

// 식사 기록 JSON API. 식사는 항상 회원의 것이라서 주소가 회원 번호로 시작한다.
@RestController
@RequestMapping("/members/{memberId}/meals")
@RequiredArgsConstructor
public class MealController {

    private final MealService mealService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MealResponse create(@PathVariable Long memberId, @Valid @RequestBody MealRequest request) {
        return mealService.create(memberId, request);
    }

    // 예: /members/1/meals?date=2027-01-14
    @GetMapping
    public List<MealResponse> getDaily(@PathVariable Long memberId,
                                       @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return mealService.getDaily(memberId, date);
    }

    @GetMapping("/{mealId}")
    public MealResponse get(@PathVariable Long memberId, @PathVariable Long mealId) {
        return mealService.get(memberId, mealId);
    }

    @PutMapping("/{mealId}")
    public MealResponse update(@PathVariable Long memberId, @PathVariable Long mealId,
                               @Valid @RequestBody MealRequest request) {
        return mealService.update(memberId, mealId, request);
    }

    @DeleteMapping("/{mealId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long memberId, @PathVariable Long mealId) {
        mealService.delete(memberId, mealId);
    }
}
