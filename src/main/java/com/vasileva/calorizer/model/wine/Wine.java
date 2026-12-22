package com.vasileva.calorizer.model.wine;

import com.vasileva.calorizer.model.user.UserProfile;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@ToString
@EqualsAndHashCode
@FieldDefaults(level = AccessLevel.PRIVATE)
@Table(name = "wine")
public class Wine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_profile_id", nullable = false)
    @ToString.Exclude
    UserProfile userProfile;

    @Column(nullable = false)
    String name;

    @Column(nullable = false)
    String brand;

    @Column(name = "wine_type", nullable = false)
    String wineType;

    @Column(nullable = false)
    String description;

    @Column(nullable = false)
    String grape;

    String region;

    String country;

    @Column(name = "vintage_year")
    Short vintageYear;

    @Column(name = "date_of_tasting")
    LocalDate dateOfTasting;

    @Column(name = "date_of_bottling")
    LocalDate dateOfBottling;

    BigDecimal strength;

    String manufacturer;

    byte[] image;

    String color;

    String aroma;

    String taste;

    BigDecimal score;

    String comments;

    @Column(name = "is_favorite", nullable = false)
    @Builder.Default
    Boolean isFavorite = false;

    @CreationTimestamp
    @Column(name = "created_at")
    LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    LocalDateTime updatedAt;
}
