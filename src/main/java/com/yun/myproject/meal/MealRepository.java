package com.yun.myproject.meal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface MealRepository extends JpaRepository<Meal, Long> {

    // 음식 목록은 꺼낼 때마다 따로 조회된다(N+1). 4단계에서 join fetch로 바꾸고 쿼리 수를 비교한다.
    @Query("""
            select m from Meal m
            where m.member.id = :memberId and m.eatenAt >= :start and m.eatenAt < :end
            order by m.eatenAt
            """)
    List<Meal> findInPeriod(@Param("memberId") Long memberId,
                            @Param("start") LocalDateTime start,
                            @Param("end") LocalDateTime end);

    // 다른 회원의 기록을 보거나 바꾸지 못하도록 회원 번호까지 함께 확인한다
    Optional<Meal> findByIdAndMemberId(Long id, Long memberId);

    // 끼니를 하나씩 지우기 때문에 cascade로 안의 음식도 함께 지워진다
    void deleteByMemberId(Long memberId);
}
