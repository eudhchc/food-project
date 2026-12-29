package com.yun.myproject.common;

import com.yun.myproject.food.Food;
import com.yun.myproject.food.FoodRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

// 서버를 켤 때 음식이 없으면 연습용 음식을 넣는다. H2 메모리 DB는 끌 때마다 비기 때문이다.
// 영양 수치는 화면 확인용 대략값이다. 실제 데이터를 넣으면 이 파일은 지운다.
@Component
@RequiredArgsConstructor
public class SampleData implements CommandLineRunner {

    private final FoodRepository foodRepository;

    @Override
    public void run(String... args) {
        if (foodRepository.count() > 0) {
            return;
        }
        foodRepository.saveAll(List.of(
                new Food("밥 1공기", 300, 65, 5, 1),
                new Food("김치찌개 1인분", 250, 12, 18, 14),
                new Food("닭가슴살 100g", 165, 0, 31, 3.6),
                new Food("삼겹살 200g", 660, 0, 34, 58),
                new Food("라면 1봉지", 500, 79, 10, 16),
                new Food("삶은 달걀 1개", 75, 0.6, 6.3, 5),
                new Food("바나나 1개", 105, 27, 1.3, 0.4),
                new Food("아메리카노 1잔", 10, 2, 0.5, 0)));
    }
}

