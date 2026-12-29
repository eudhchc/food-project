package com.yun.myproject.web;

import com.yun.myproject.common.ConflictException;
import com.yun.myproject.food.FoodRequest;
import com.yun.myproject.food.FoodService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// 음식 화면. 돌려주는 문자열은 templates 폴더의 html 파일 이름이다.
@Controller
@RequestMapping("/web/foods")
@RequiredArgsConstructor
public class FoodPageController {

    private final FoodService foodService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String name, Model model) {
        model.addAttribute("name", name);
        model.addAttribute("foods", foodService.search(name));
        return "foods/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("form", FoodRequest.empty());
        return "foods/form";
    }

    // BindingResult는 @Valid 바로 뒤에 와야 한다. 검증 오류가 있으면 입력 화면을 다시 보여 준다.
    @PostMapping("/new")
    public String create(@Valid @ModelAttribute("form") FoodRequest form, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "foods/form";
        }
        foodService.create(form);
        return "redirect:/web/foods"; // 새로고침해도 두 번 등록되지 않게 다시 이동시킨다
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("form", FoodRequest.from(foodService.get(id)));
        return "foods/form";
    }

    @PostMapping("/{id}/edit")
    public String edit(@PathVariable Long id,
                       @Valid @ModelAttribute("form") FoodRequest form, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "foods/form";
        }
        foodService.update(id, form);
        return "redirect:/web/foods";
    }

    // HTML 폼은 GET과 POST만 보낼 수 있어서 DELETE 대신 POST를 쓴다
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            foodService.delete(id);
        } catch (ConflictException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/web/foods";
    }
}
