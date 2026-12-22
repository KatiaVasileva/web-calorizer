package com.vasileva.calorizer.service;

import com.vasileva.calorizer.exception.ItemExistsException;
import com.vasileva.calorizer.exception.ItemNotFoundException;
import com.vasileva.calorizer.exception.UserProfileNotFoundException;
import com.vasileva.calorizer.mapper.FoodMapper;
import com.vasileva.calorizer.model.food.Food;
import com.vasileva.calorizer.model.food.FoodIn;
import com.vasileva.calorizer.model.food.FoodOut;
import com.vasileva.calorizer.model.user.UserProfile;
import com.vasileva.calorizer.repository.FoodRepository;
import com.vasileva.calorizer.repository.UserProfileRepository;
import com.vasileva.calorizer.util.ServiceHelper;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FoodService {

    public final FoodRepository foodRepository;
    public final UserProfileRepository userProfileRepository;
    public final FoodMapper foodMapper;
    private final MeterRegistry meterRegistry;

    @Transactional
    public FoodOut addFood(FoodIn input, String username) {
        Food food = foodMapper.in(input);
        UserProfile userProfile = userProfileRepository.findByUser_Name(username)
                .orElseThrow(() -> new UserProfileNotFoundException(String.format(
                        "User profile with name=%s not found", username)));
        food.setUserProfile(userProfile);
        Food savedFood = foodRepository.save(food);
        meterRegistry.counter("list.food.added",
                "category", input.getFoodCategory().name(), // Разделит метрику по категориям
                "status", "success"
        ).increment();
        return foodMapper.out(savedFood);
    }

    public List<FoodOut> getAllFoods() {
        return foodRepository
                .findAll()
                .stream()
                .map(foodMapper::out)
                .collect(Collectors.toList());
    }

    public List<FoodOut> getAllSortedByField(String field) {
        Sort sort;
        if (Objects.equals(field, "isFavorite") || Objects.equals(field, "createdAt")) {
            sort = Sort.by(Sort.Direction.DESC, field);
        } else {
            sort = Sort.by(Sort.Direction.ASC, field);
        }
        return foodRepository.findAll(sort)
                .stream()
                .map(foodMapper::out)
                .toList();
    }

    @Transactional(readOnly = true)
    public Page<FoodOut> getAllSortedByFieldWithPagination(String field, Pageable pageable) {
        Pageable sortedPageable = ServiceHelper.sortByFieldWithPagination(field, pageable);
        return foodRepository.findAll(sortedPageable)
                .map(foodMapper::out);
    }

    @Transactional(readOnly = true)
    public Page<FoodOut> getAllSortedByFieldWithPaginationAndSearch(String search, String field, Pageable pageable) {
        Pageable sortedPageable = ServiceHelper.sortByFieldWithPagination(field, pageable);

        Page<Food> foods;

        if (search == null || search.isBlank()) {
            foods = foodRepository.findAll(sortedPageable);
        } else {
            foods = foodRepository.findByNameContainingIgnoreCase(
                    search.trim(),
                    sortedPageable
            );
        }
        return foods.map(foodMapper::out);
    }

    public FoodOut getFoodById(Long id) {
        return foodRepository.findById(id).map(foodMapper::out)
                .orElseThrow(() -> new ItemNotFoundException(String.format("Food with id=%d not found", id)));
    }

    @Transactional
    public FoodOut updateFood(FoodIn input, Long id) {
        Food updatedFood = foodRepository.findById(id)
                .orElseThrow(() -> new ItemNotFoundException(String.format("Food with id=%d not found", id)));
        if (!updatedFood.getName().equals(input.getName())) {

            boolean exists = foodRepository.existsByName(input.getName());

            if (exists) {
                throw new ItemExistsException(String.format("Food with name=%s already exists", input.getName()));
            }
        }

        foodMapper.update(input, updatedFood);
        return foodMapper.out(foodRepository.save(updatedFood));
    }

    @Transactional
    public FoodOut toggleFavorite(Long id) {
        Food food = foodRepository.findById(id)
                .orElseThrow(() -> new ItemNotFoundException(String.format("Food with id=%d not found", id)));

        food.setIsFavorite(!food.getIsFavorite());
        food.setUpdatedAt(LocalDateTime.now());

        return foodMapper.out(foodRepository.save(food));
    }

    @Transactional
    public void deleteFoodById(Long id) {
        foodRepository.deleteById(id);
    }

}
