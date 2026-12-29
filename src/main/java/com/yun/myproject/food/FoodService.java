package com.yun.myproject.food;

import com.yun.myproject.common.ConflictException;
import com.yun.myproject.common.NotFoundException;
import com.yun.myproject.meal.MealItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FoodService {

    private final FoodRepository foodRepository;
    private final MealItemRepository mealItemRepository;

    @Transactional
    public FoodResponse create(FoodRequest request) {
        return FoodResponse.from(foodRepository.save(request.toEntity()));
    }

    public FoodResponse get(Long id) {
        return FoodResponse.from(find(id));
    }

    public List<FoodResponse> search(String name) {
        return foodRepository.findByNameContainingOrderByName(name).stream()
                .map(FoodResponse::from)
                .toList();
    }

    // save를 부르지 않아도 값이 바뀐 것을 JPA가 감지해 UPDATE를 보낸다(변경 감지)
    @Transactional
    public FoodResponse update(Long id, FoodRequest request) {
        Food food = find(id);
        food.update(request.name(), request.calories(), request.carbs(),
                request.protein(), request.fat());
        return FoodResponse.from(food);
    }

    @Transactional
    public void delete(Long id) {
        Food food = find(id);
        if (mealItemRepository.existsByFoodId(id)) {
            throw new ConflictException("식사 기록에 쓰인 음식은 삭제할 수 없습니다.");
        }
        foodRepository.delete(food);
    }

    private Food find(Long id) {
        return foodRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("음식을 찾을 수 없습니다. id=" + id));
    }
}
