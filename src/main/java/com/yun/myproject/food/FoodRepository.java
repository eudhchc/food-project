package com.yun.myproject.food;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

// 인터페이스만 쓰면 Spring Data JPA가 구현체를 만든다
public interface FoodRepository extends JpaRepository<Food, Long> {

    // where name like %name% order by name
    List<Food> findByNameContainingOrderByName(String name);
}
