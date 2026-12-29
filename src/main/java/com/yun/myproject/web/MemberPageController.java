package com.yun.myproject.web;

import com.yun.myproject.common.ConflictException;
import com.yun.myproject.meal.MealType;
import com.yun.myproject.member.ActivityLevel;
import com.yun.myproject.member.Gender;
import com.yun.myproject.member.GoalType;
import com.yun.myproject.member.MemberRequest;
import com.yun.myproject.member.MemberResponse;
import com.yun.myproject.member.MemberService;
import com.yun.myproject.summary.DailySummaryService;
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

@Controller
@RequestMapping("/web/members")
@RequiredArgsConstructor
public class MemberPageController {

    private final MemberService memberService;
    private final DailySummaryService dailySummaryService;

    // 이 컨트롤러의 모든 화면에서 선택 목록으로 쓸 값을 Model에 넣는다
    @ModelAttribute("genders")
    public Gender[] genders() {
        return Gender.values();
    }

    @ModelAttribute("activityLevels")
    public ActivityLevel[] activityLevels() {
        return ActivityLevel.values();
    }

    @ModelAttribute("goalTypes")
    public GoalType[] goalTypes() {
        return GoalType.values();
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("members", memberService.getAll());
        return "members/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("form", MemberRequest.empty());
        return "members/form";
    }

    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("form") MemberRequest form, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "members/form";
        }
        try {
            MemberResponse member = memberService.create(form);
            return "redirect:/web/members/" + member.id();
        } catch (ConflictException e) {
            bindingResult.rejectValue("email", "duplicate", e.getMessage());
            return "members/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("form", MemberRequest.from(memberService.get(id)));
        model.addAttribute("memberId", id); // 이 값이 있으면 화면이 수정 모드가 된다
        return "members/form";
    }

    @PostMapping("/{id}/edit")
    public String edit(@PathVariable Long id,
                       @Valid @ModelAttribute("form") MemberRequest form, BindingResult bindingResult,
                       Model model) {
        if (!bindingResult.hasErrors()) {
            try {
                memberService.update(id, form);
                return "redirect:/web/members/" + id;
            } catch (ConflictException e) {
                bindingResult.rejectValue("email", "duplicate", e.getMessage());
            }
        }
        model.addAttribute("memberId", id);
        return "members/form";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        memberService.delete(id);
        return "redirect:/web/members";
    }

    // 하루 요약 화면. date가 없으면 오늘을 보여 준다.
    @GetMapping("/{id}")
    public String daily(@PathVariable Long id,
                        @RequestParam(required = false)
                        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                        Model model) {
        LocalDate day = date == null ? LocalDate.now() : date;
        model.addAttribute("member", memberService.get(id));
        model.addAttribute("summary", dailySummaryService.getSummary(id, day));
        model.addAttribute("mealTypes", MealType.values());
        return "members/daily";
    }
}
