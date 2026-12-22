package com.vasileva.calorizer.service;

import com.vasileva.calorizer.exception.ItemExistsException;
import com.vasileva.calorizer.exception.ItemNotFoundException;
import com.vasileva.calorizer.exception.UserProfileNotFoundException;
import com.vasileva.calorizer.mapper.WineMapper;
import com.vasileva.calorizer.model.user.UserProfile;
import com.vasileva.calorizer.model.wine.Wine;
import com.vasileva.calorizer.model.wine.WineIn;
import com.vasileva.calorizer.model.wine.WineOut;
import com.vasileva.calorizer.repository.UserProfileRepository;
import com.vasileva.calorizer.repository.WineRepository;
import com.vasileva.calorizer.util.ServiceHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WineService {
    public final WineRepository wineRepository;
    public final UserProfileRepository userProfileRepository;
    public final WineMapper wineMapper;

    @Transactional
    public WineOut addWine(WineIn input, String username) {
        Wine wine = wineMapper.in(input);
        UserProfile userProfile = userProfileRepository.findByUser_Name(username)
                .orElseThrow(() -> new UserProfileNotFoundException(String.format(
                        "User profile with name=%s not found", username)));
        wine.setUserProfile(userProfile);
        Wine savedWine = wineRepository.save(wine);
        return wineMapper.out(savedWine);
    }

    @Transactional(readOnly = true)
    public Page<WineOut> getAllSortedByFieldWithPaginationAndSearch(String search, String field, Pageable pageable) {
        Pageable sortedPageable = ServiceHelper.sortByFieldWithPagination(field, pageable);

        Page<Wine> wines;

        if (search == null || search.isBlank()) {
            wines = wineRepository.findAll(sortedPageable);
        } else {
            wines = wineRepository.findByNameContainingIgnoreCase(
                    search.trim(),
                    sortedPageable
            );
        }

        return wines.map(wineMapper::out);
    }

    public WineOut getWineById(Long id) {
        return wineRepository.findById(id).map(wineMapper::out)
                .orElseThrow(() -> new ItemNotFoundException(String.format("Wine with id=%d not found", id)));
    }

    @Transactional
    public WineOut updateWine(WineIn input, Long id) {
        Wine updatedWine = wineRepository.findById(id)
                .orElseThrow(() -> new ItemNotFoundException(String.format("Wine with id=%d not found", id)));
        if (!updatedWine.getName().equals(input.getName())) {

            boolean exists = wineRepository.existsByName(input.getName());

            if (exists) {
                throw new ItemExistsException(String.format("Wine with name=%s already exists", input.getName()));
            }
        }

        wineMapper.update(input, updatedWine);
        return wineMapper.out(wineRepository.save(updatedWine));
    }

    @Transactional
    public WineOut toggleFavorite(Long id) {
        Wine wine = wineRepository.findById(id)
                .orElseThrow(() -> new ItemNotFoundException(String.format("Wine with id=%d not found", id)));

        wine.setIsFavorite(!wine.getIsFavorite());
        wine.setUpdatedAt(LocalDateTime.now());

        return wineMapper.out(wineRepository.save(wine));
    }

    @Transactional
    public void deleteWineById(Long id) {
        wineRepository.deleteById(id);
    }

}
