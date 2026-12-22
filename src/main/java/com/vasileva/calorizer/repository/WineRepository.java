package com.vasileva.calorizer.repository;

import com.vasileva.calorizer.model.wine.Wine;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WineRepository extends JpaRepository<Wine, Long> {
    boolean existsByName(@NotBlank(message = "Необходимо указать название") @Size(min = 3, max = 255) String name);

    Page<Wine> findByNameContainingIgnoreCase(String search, Pageable pageable);
}
