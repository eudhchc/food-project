package com.yun.myproject.web;

import com.yun.myproject.food.FoodService;
import com.yun.myproject.meal.MealRequest;
import com.yun.myproject.meal.MealService;
import com.yun.myproject.meal.MealType;
import com.yun.myproject.member.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

@Controller
@RequestMapping("/web/members/{memberId}/meals")
@RequiredArgsConstructor
public class MealPageController {

    private final MealService mealService;
    private final MemberService memberService;
    private final FoodService foodService;

    @GetMapping("/new")
    public String createForm(@PathVariable Long memberId,
                             @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                             @RequestParam(required = false) MealType type,
                             Model model) {
        LocalTime now = LocalTime.now().truncatedTo(ChronoUnit.MINUTES);
        model.addAttribute("form", MealRequest.empty(type, date.atTime(now)));
        addFormData(memberId, model);
        return "meals/form";
    }

    @PostMapping("/new")
    public String create(@PathVariable Long memberId,
                         @Valid @ModelAttribute("form") MealRequest form, BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            addFormData(memberId, model);
            return "meals/form";
        }
        mealService.create(memberId, form);
        return "redirect:/web/members/" + memberId + "?date=" + form.eatenAt().toLocalDate();
    }

    @GetMapping("/{mealId}/edit")
    public String editForm(@PathVariable Long memberId, @PathVariable Long mealId, Model model) {
        model.addAttribute("form", MealRequest.from(mealService.get(memberId, mealId)));
        addFormData(memberId, model);
        return "meals/form";
    }

    @PostMapping("/{mealId}/edit")
    public String edit(@PathVariable Long memberId, @PathVariable Long mealId,
                       @Valid @ModelAttribute("form") MealRequest form, BindingResult bindingResult,
                       Model model) {
        if (bindingResult.hasErrors()) {
            addFormData(memberId, model);
            return "meals/form";
        }
        mealService.update(memberId, mealId, form);
        return "redirect:/web/members/" + memberId + "?date=" + form.eatenAt().toLocalDate();
    }

    @PostMapping("/{mealId}/delete")
    public String delete(@PathVariable Long memberId, @PathVariable Long mealId,
                         @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        mealService.delete(memberId, mealId);
        return "redirect:/web/members/" + memberId + "?date=" + date;
    }

    // 폼을 그릴 때마다 필요한 값
    private void addFormData(Long memberId, Model model) {
        model.addAttribute("member", memberService.get(memberId));
        model.addAttribute("mealTypes", MealType.values());
        model.addAttribute("foods", foodService.search(""));
    }
}
