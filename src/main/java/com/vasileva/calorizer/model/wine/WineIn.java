package com.vasileva.calorizer.model.wine;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class WineIn {
    @Positive
    Long id;

    @NotBlank(message = "Необходимо указать название")
    @Size(min = 3, max = 255)
    String name;

    @NotBlank(message = "Необходимо указать бренд")
    @Size(max = 255)
    String brand;

    @NotBlank(message = "Необходимо указать тип вина")
    @Size(max = 100)
    @JsonProperty("wineType")
    String wineType;

    @NotBlank(message = "Необходимо ввести описание")
    @Size(max = 255)
    String description;

    @NotBlank(message = "Необходимо указать сорт винограда")
    @Size(max = 255)
    String grape;

    @Size(max = 255)
    String region;

    @Size(max = 255)
    String country;

    @Min(value = 1900, message = "Недопустимое значение")
    @Max(value = 2100, message = "Недопустимое значение")
    Short vintageYear;

    // Валидация даты
    LocalDate dateOfTasting;

    // Валидация даты
    LocalDate dateOfBottling;

    @Min(value = 0, message = "Значение не может быть меньше 0")
    @Max(value = 100, message = "Значение не может быть больше 100")
    BigDecimal strength;

    @Size(max = 255)
    String manufacturer;

    @Size(max = 2 * 1024 * 1024, message = "Фотография не должна превышать 2 МБ")
    byte[] image;

    @Size(max = 100)
    String color;

    @Size(max = 255)
    String aroma;

    @Size(max = 255)
    String taste;

    @Min(value = 0, message = "Значение не может быть меньше 0")
    @Max(value = 5, message = "Значение не может быть больше 5")
    BigDecimal score;

    String comments;

    Boolean isFavorite;
}
