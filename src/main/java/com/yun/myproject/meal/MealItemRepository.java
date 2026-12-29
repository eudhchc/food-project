package com.yun.myproject.meal;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MealItemRepository extends JpaRepository<MealItem, Long> {

    // 이 음식을 먹은 기록이 하나라도 있는지
    boolean existsByFoodId(Long foodId);
}
