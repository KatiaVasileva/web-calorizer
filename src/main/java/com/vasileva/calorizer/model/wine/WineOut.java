package com.vasileva.calorizer.model.wine;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WineOut {
    Long id;

    Long userProfileId;

    String name;

    String brand;

    String wineType;

    String description;

    String grape;

    String region;

    String country;

    Short vintageYear;

    LocalDate dateOfTasting;

    LocalDate dateOfBottling;

    BigDecimal strength;

    String manufacturer;

    byte[] image;

    String color;

    String aroma;

    String taste;

    BigDecimal score;

    String comments;

    Boolean isFavorite;

    LocalDateTime createdAt;

    LocalDateTime updatedAt;
}
