package com.vasileva.calorizer.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DailyLimitRequest(@NotNull @Positive Integer calories,
                                @NotNull @Positive Integer proteins,
                                @NotNull @Positive Integer fats,
                                @NotNull @Positive Integer carbohydrates) {
}
