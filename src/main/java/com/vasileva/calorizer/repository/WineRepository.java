package com.vasileva.calorizer.repository;

import com.vasileva.calorizer.model.wine.Wine;
import com.vasileva.calorizer.model.wine.WineStatsRow;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WineRepository extends JpaRepository<Wine, Long> {
    Page<Wine> findAllByUserProfile_User_Name(
            String username, Pageable pageable);

    Page<Wine> findByUserProfile_User_NameAndNameContainingIgnoreCase(
            String username, String search, Pageable pageable);

    Optional<Wine> findByIdAndUserProfile_User_Name(
            Long id, String username);

    boolean existsByUserProfile_User_NameAndName(
            String username, String name);

    @Query("""
        SELECT DISTINCT TRIM(w.brand)
        FROM Wine w
        WHERE w.userProfile.user.name = :username
          AND TRIM(w.brand) <> ''
        ORDER BY TRIM(w.brand)
        """)
    List<String> findDistinctBrands(
            @Param("username") String username
    );

    @Query("""
        SELECT w FROM Wine w
        WHERE w.userProfile.user.name = :username
          AND (:search = '' OR
               LOCATE(LOWER(:search), LOWER(w.name)) > 0)
          AND (:brand = '' OR
               LOWER(TRIM(w.brand)) = LOWER(:brand))
        """)
    Page<Wine> findByFilters(
            @Param("username") String username,
            @Param("search") String search,
            @Param("brand") String brand,
            Pageable pageable
    );

    @Query("""
        SELECT new com.vasileva.calorizer.model.wine.WineStatsRow(
            w.id,
            w.name,
            w.brand,
            w.wineType,
            w.country,
            w.region,
            w.grape,
            w.dateOfTasting,
            w.score,
            w.isFavorite
        )
        FROM Wine w
        WHERE w.userProfile.user.name = :username
        """)
    List<WineStatsRow> findStatisticsByUsername(
            @Param("username") String username
    );
}
