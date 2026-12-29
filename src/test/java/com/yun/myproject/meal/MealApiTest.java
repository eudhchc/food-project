package com.yun.myproject.meal;

import com.yun.myproject.food.Food;
import com.yun.myproject.food.FoodRepository;
import com.yun.myproject.member.ActivityLevel;
import com.yun.myproject.member.Gender;
import com.yun.myproject.member.GoalType;
import com.yun.myproject.member.Member;
import com.yun.myproject.member.MemberRepository;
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
class MealApiTest {

    @Autowired MockMvc mockMvc;
    @Autowired MemberRepository memberRepository;
    @Autowired FoodRepository foodRepository;
    @Autowired MealRepository mealRepository;
    @Autowired MealItemRepository mealItemRepository;
    @Autowired EntityManager entityManager;

    Food rice;
    Food egg;
    String url;
    Long mealId;

    @BeforeEach
    void setUp() {
        Member member = memberRepository.save(new Member("test@test.com", "윤", Gender.MALE,
                LocalDate.of(2001, 5, 1), 175, 70, ActivityLevel.MODERATE, GoalType.LOSE));
        rice = foodRepository.save(new Food("시험용 밥", 300, 65, 5, 1));
        egg = foodRepository.save(new Food("시험용 달걀", 75, 0.6, 6.3, 5));
        Meal meal = new Meal(member, MealType.LUNCH, LocalDateTime.of(2026, 12, 27, 12, 30));
        meal.addItem(rice, 1);
        mealId = mealRepository.save(meal).getId();
        entityManager.flush();
        entityManager.clear();
        url = "/members/" + member.getId() + "/meals";
    }

    private String json(Long foodId, double quantity) {
        return """
                {"mealType": "DINNER", "eatenAt": "2026-12-27T19:00",
                 "items": [{"foodId": %d, "quantity": %s}]}
                """.formatted(foodId, quantity);
    }

    @Test
    void 등록하고_날짜로_조회() throws Exception {
        mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json(egg.getId(), 2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.totalCalories").value(150));
        mockMvc.perform(get(url).param("date", "2026-12-27"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
        mockMvc.perform(get(url).param("date", "2026-12-28"))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void 수정하면_음식_목록이_바뀐다() throws Exception {
        mockMvc.perform(put(url + "/" + mealId).contentType(MediaType.APPLICATION_JSON).content(json(egg.getId(), 3)))
                .andExpect(status().isOk());
        entityManager.flush();
        entityManager.clear();

        mockMvc.perform(get(url + "/" + mealId))
                .andExpect(jsonPath("$.mealType").value("DINNER"))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].foodName").value("시험용 달걀"))
                .andExpect(jsonPath("$.totalCalories").value(225));
        assertEquals(1, mealItemRepository.count()); // 예전 음식은 DB에서도 지워졌다
    }

    @Test
    void 삭제하면_204() throws Exception {
        mockMvc.perform(delete(url + "/" + mealId)).andExpect(status().isNoContent());
        assertEquals(0, mealRepository.count());
    }

    @Test
    void 음식이_없으면_400_모르는_음식이면_404() throws Exception {
        mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"mealType\": \"LUNCH\", \"eatenAt\": \"2026-12-27T12:00\", \"items\": []}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json(999999L, 1)))
                .andExpect(status().isNotFound());
    }

    @Test
    void 다른_회원의_주소로는_볼_수도_바꿀_수도_없다() throws Exception {
        String other = "/members/999999/meals/" + mealId;
        mockMvc.perform(get(other)).andExpect(status().isNotFound());
        mockMvc.perform(put(other).contentType(MediaType.APPLICATION_JSON).content(json(egg.getId(), 1)))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete(other)).andExpect(status().isNotFound());
        mockMvc.perform(get("/members/999999/meals").param("date", "2026-12-27")).andExpect(status().isNotFound());
    }
}
