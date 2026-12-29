package com.yun.myproject.meal;

import com.yun.myproject.food.Food;
import com.yun.myproject.member.Member;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Meal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id")
    private Member member;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MealType mealType;

    @Column(nullable = false)
    private LocalDateTime eatenAt;

    // mappedBy: 외래키는 MealItem.meal이 관리한다
    // cascade, orphanRemoval: 끼니를 저장하거나 지우면 안의 음식도 함께 저장되고 지워진다
    @OneToMany(mappedBy = "meal", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<MealItem> items = new ArrayList<>();

    public Meal(Member member, MealType mealType, LocalDateTime eatenAt) {
        this.member = member;
        this.mealType = mealType;
        this.eatenAt = eatenAt;
    }

    public void update(MealType mealType, LocalDateTime eatenAt) {
        this.mealType = mealType;
        this.eatenAt = eatenAt;
    }

    // orphanRemoval 때문에 목록에서 빠진 MealItem은 DB에서도 지워진다
    public void clearItems() {
        items.clear();
    }

    public void addItem(Food food, double quantity) {
        items.add(new MealItem(this, food, quantity));
    }
}
