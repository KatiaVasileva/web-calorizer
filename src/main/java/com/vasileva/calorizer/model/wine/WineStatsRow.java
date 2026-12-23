package com.vasileva.calorizer.model.wine;

import java.math.BigDecimal;
import java.time.LocalDate;

public record WineStatsRow(
        Long id,
        String name,
        String brand,
        String wineType,
        String country,
        String region,
        String grape,
        LocalDate dateOfTasting,
        BigDecimal score,
        Boolean isFavorite
) {
}
