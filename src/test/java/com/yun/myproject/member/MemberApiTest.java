package com.yun.myproject.member;

import com.yun.myproject.food.Food;
import com.yun.myproject.food.FoodRepository;
import com.yun.myproject.meal.Meal;
import com.yun.myproject.meal.MealItemRepository;
import com.yun.myproject.meal.MealRepository;
import com.yun.myproject.meal.MealType;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MemberApiTest {

    @Autowired MockMvc mockMvc;
    @Autowired MemberRepository memberRepository;
    @Autowired FoodRepository foodRepository;
    @Autowired MealRepository mealRepository;
    @Autowired MealItemRepository mealItemRepository;
    @Autowired EntityManager entityManager;

    Long id;

    @BeforeEach
    void setUp() {
        id = memberRepository.save(member("first@test.com")).getId();
    }

    private Member member(String email) {
        return new Member(email, "윤", Gender.MALE, LocalDate.of(2001, 5, 1),
                175, 70, ActivityLevel.MODERATE, GoalType.LOSE);
    }

    private String json(String email, double weight) {
        return """
                {"email": "%s", "nickname": "윤", "gender": "MALE", "birthDate": "2001-05-01",
                 "height": 175, "weight": %s, "activityLevel": "MODERATE", "goalType": "LOSE"}
                """.formatted(email, weight);
    }

    @Test
    void 등록하면_201_조회하면_200() throws Exception {
        mockMvc.perform(post("/members").contentType(MediaType.APPLICATION_JSON).content(json("new@test.com", 70)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists());
        mockMvc.perform(get("/members/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("first@test.com"));
        mockMvc.perform(get("/members")).andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void 이메일은_그대로_두고_몸무게만_수정() throws Exception {
        mockMvc.perform(put("/members/" + id).contentType(MediaType.APPLICATION_JSON).content(json("first@test.com", 65)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.weight").value(65));
    }

    @Test
    void 다른_회원의_이메일로_바꾸면_409() throws Exception {
        memberRepository.save(member("second@test.com"));
        mockMvc.perform(put("/members/" + id).contentType(MediaType.APPLICATION_JSON).content(json("second@test.com", 70)))
                .andExpect(status().isConflict());
    }

    @Test
    void 몸무게가_0이면_400() throws Exception {
        mockMvc.perform(put("/members/" + id).contentType(MediaType.APPLICATION_JSON).content(json("first@test.com", 0)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void 삭제하면_식사_기록도_지워지고_음식은_남는다() throws Exception {
        Food food = foodRepository.save(new Food("시험용 음식", 100, 1, 1, 1));
        Meal meal = new Meal(memberRepository.findById(id).orElseThrow(), MealType.LUNCH, LocalDateTime.now());
        meal.addItem(food, 1);
        mealRepository.save(meal);
        entityManager.flush(); // 실제 요청처럼 DB에 저장된 상태에서 시작한다
        entityManager.clear();

        mockMvc.perform(delete("/members/" + id)).andExpect(status().isNoContent());
        entityManager.flush();

        assertEquals(0, mealRepository.count());
        assertEquals(0, mealItemRepository.count());
        assertEquals(true, foodRepository.existsById(food.getId()));
        mockMvc.perform(get("/members/" + id)).andExpect(status().isNotFound());
    }
}
