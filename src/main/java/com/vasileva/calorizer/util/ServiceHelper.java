package com.vasileva.calorizer.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Pageable;

import java.util.Objects;
import java.util.Set;

public class ServiceHelper {

    public static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "name",
            "brand",
            "grape",
            "country",
            "dateOfTasting",
            "dateOfBottling",
            "manufacturer",
            "createdAt",
            "isFavorite",
            "foodCategory",
            "calories",
            "proteins",
            "fats",
            "carbohydrates"
    );

    private ServiceHelper() {
    }

    public static Pageable sortByFieldWithPagination(String field, Pageable pageable) {
        if(!ALLOWED_SORT_FIELDS.contains(field)) {
            throw new IllegalArgumentException(
                    "Недопустимое поле для сортировки: " + field
            );
        }

        Sort.Direction direction = Objects.equals(field, "isFavorite")
                || Objects.equals(field, "createdAt") || Objects.equals(field, "dateOfTasting")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        return PageRequest.of(
                pageable.getPageNumber(),
                pageable.getPageSize(),
                Sort.by(direction, field));
    }
}
