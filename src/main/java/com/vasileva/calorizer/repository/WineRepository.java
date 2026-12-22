package com.vasileva.calorizer.repository;

import com.vasileva.calorizer.model.wine.Wine;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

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
}
