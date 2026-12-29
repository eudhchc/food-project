package com.yun.myproject.food;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional // 테스트가 끝나면 저장한 데이터를 되돌린다
class FoodApiTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    FoodRepository foodRepository;

    private static final String APPLE = """
            {"name": "사과", "calories": 95, "carbs": 25, "protein": 0.5, "fat": 0.3}
            """;

    @Test
    void 등록하면_201() throws Exception {
        mockMvc.perform(post("/foods").contentType(MediaType.APPLICATION_JSON).content(APPLE))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("사과"));
    }

    @Test
    void 이름이_비면_400() throws Exception {
        mockMvc.perform(post("/foods").contentType(MediaType.APPLICATION_JSON)
                        .content(APPLE.replace("사과", "")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void 이름으로_검색하고_수정하고_삭제() throws Exception {
        Long id = foodRepository.save(new Food("시험용 두부", 80, 2, 8, 5)).getId();

        mockMvc.perform(get("/foods").param("name", "용 두"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("시험용 두부"));
        mockMvc.perform(put("/foods/" + id).contentType(MediaType.APPLICATION_JSON).content(APPLE))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.calories").value(95));
        mockMvc.perform(delete("/foods/" + id))
                .andExpect(status().isNoContent());
    }

    @Test
    void 없는_음식은_404() throws Exception {
        mockMvc.perform(get("/foods/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("음식을 찾을 수 없습니다. id=999999"));
    }
}
