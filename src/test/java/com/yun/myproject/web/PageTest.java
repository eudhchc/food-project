package com.yun.myproject.web;

import com.yun.myproject.food.Food;
import com.yun.myproject.food.FoodRepository;
import com.yun.myproject.meal.MealRepository;
import com.yun.myproject.member.ActivityLevel;
import com.yun.myproject.member.Gender;
import com.yun.myproject.member.GoalType;
import com.yun.myproject.member.Member;
import com.yun.myproject.member.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PageTest {

    @Autowired MockMvc mockMvc;
    @Autowired MemberRepository memberRepository;
    @Autowired FoodRepository foodRepository;
    @Autowired MealRepository mealRepository;

    Member member;
    Food food;

    @BeforeEach
    void setUp() {
        // 2026-12-27 기준 만 25세, 목표 2094.31kcal
        member = memberRepository.save(new Member("test@test.com", "윤", Gender.MALE,
                LocalDate.of(2001, 5, 1), 175, 70, ActivityLevel.MODERATE, GoalType.LOSE));
        food = foodRepository.save(new Food("시험용 음식", 1292, 100, 50, 40));
    }

    private MockHttpServletRequestBuilder saveMeal(String quantity) {
        return post("/web/members/" + member.getId() + "/meals/new")
                .param("mealType", "LUNCH")
                .param("eatenAt", "2026-12-27T12:30")
                .param("items[0].foodId", food.getId().toString())
                .param("items[0].quantity", quantity);
    }

    @Test
    void 목표를_넘으면_운동_시간이_보인다() throws Exception {
        mockMvc.perform(saveMeal("2")) // 2584kcal
                .andExpect(redirectedUrl("/web/members/" + member.getId() + "?date=2026-12-27"));

        mockMvc.perform(get("/web/members/" + member.getId()).param("date", "2026-12-27"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("2,584")))
                .andExpect(content().string(containsString("490 kcal 더 먹었습니다")))
                .andExpect(content().string(containsString("50분"))); // 자전거 MET 8
    }

    @Test
    void 목표보다_적으면_남은_칼로리가_보인다() throws Exception {
        mockMvc.perform(saveMeal("1"));

        mockMvc.perform(get("/web/members/" + member.getId()).param("date", "2026-12-27"))
                .andExpect(content().string(containsString("802 kcal 남았습니다")));
    }

    @Test
    void 먹은_양이_0이면_저장하지_않고_폼을_다시_보여_준다() throws Exception {
        mockMvc.perform(saveMeal("0"))
                .andExpect(status().isOk())
                .andExpect(view().name("meals/form"))
                .andExpect(content().string(containsString("먹은 양은 0보다 커야 합니다.")));
        assertEquals(0, mealRepository.count());
    }

    @Test
    void 다른_회원의_기록은_지울_수_없다() throws Exception {
        mockMvc.perform(saveMeal("1"));
        Long mealId = mealRepository.findAll().getFirst().getId();

        mockMvc.perform(post("/web/members/999999/meals/" + mealId + "/delete").param("date", "2026-12-27"))
                .andExpect(status().isNotFound());
        assertEquals(1, mealRepository.count());

        mockMvc.perform(post("/web/members/" + member.getId() + "/meals/" + mealId + "/delete")
                        .param("date", "2026-12-27"))
                .andExpect(status().is3xxRedirection());
        assertEquals(0, mealRepository.count());
    }

    @Test
    void 기록에_쓰인_음식은_삭제되지_않는다() throws Exception {
        mockMvc.perform(saveMeal("1"));

        mockMvc.perform(post("/web/foods/" + food.getId() + "/delete"))
                .andExpect(redirectedUrl("/web/foods"))
                .andExpect(flash().attribute("error", "식사 기록에 쓰인 음식은 삭제할 수 없습니다."));
    }

    @Test
    void 같은_이메일이면_가입_화면에_오류가_보인다() throws Exception {
        mockMvc.perform(post("/web/members/new")
                        .param("email", "test@test.com").param("nickname", "둘째")
                        .param("gender", "FEMALE").param("birthDate", "2000-01-01")
                        .param("height", "160").param("weight", "55")
                        .param("activityLevel", "LOW").param("goalType", "MAINTAIN"))
                .andExpect(view().name("members/form"))
                .andExpect(content().string(containsString("이미 등록된 이메일입니다.")));
    }

    @Test
    void 빈_값으로_가입하면_칸마다_오류가_난다() throws Exception {
        mockMvc.perform(post("/web/members/new")
                        .param("email", "").param("nickname", "").param("gender", "")
                        .param("birthDate", "").param("height", "").param("weight", "0")
                        .param("activityLevel", "").param("goalType", ""))
                .andExpect(view().name("members/form"))
                .andExpect(model().attributeHasFieldErrors("form", "email", "nickname", "gender",
                        "birthDate", "height", "weight", "activityLevel", "goalType"));
    }

    @Test
    void 화면에서_회원을_수정하고_식사를_수정한다() throws Exception {
        mockMvc.perform(saveMeal("1"));
        Long mealId = mealRepository.findAll().getFirst().getId();
        String memberUrl = "/web/members/" + member.getId();

        mockMvc.perform(get(memberUrl + "/edit")).andExpect(content().string(containsString("test@test.com")));
        mockMvc.perform(post(memberUrl + "/edit")
                        .param("email", "test@test.com").param("nickname", "새이름")
                        .param("gender", "MALE").param("birthDate", "2001-05-01")
                        .param("height", "175").param("weight", "65")
                        .param("activityLevel", "MODERATE").param("goalType", "LOSE"))
                .andExpect(redirectedUrl(memberUrl));

        mockMvc.perform(get(memberUrl + "/meals/" + mealId + "/edit")).andExpect(status().isOk());
        mockMvc.perform(post(memberUrl + "/meals/" + mealId + "/edit")
                        .param("mealType", "DINNER").param("eatenAt", "2026-12-27T19:00")
                        .param("items[0].foodId", food.getId().toString()).param("items[0].quantity", "3"))
                .andExpect(redirectedUrl(memberUrl + "?date=2026-12-27"));

        mockMvc.perform(get(memberUrl).param("date", "2026-12-27"))
                .andExpect(content().string(containsString("새이름")))
                .andExpect(content().string(containsString("3,876")));
    }

    @Test
    void 모든_화면이_열린다() throws Exception {
        for (String url : new String[]{"/web/members", "/web/members/new", "/web/foods", "/web/foods/new",
                "/web/foods/" + food.getId() + "/edit",
                "/web/members/" + member.getId(),
                "/web/members/" + member.getId() + "/meals/new?date=2026-12-27"}) {
            mockMvc.perform(get(url)).andExpect(status().isOk());
        }
        mockMvc.perform(get("/web/members/999999")).andExpect(status().isNotFound());
    }
}
