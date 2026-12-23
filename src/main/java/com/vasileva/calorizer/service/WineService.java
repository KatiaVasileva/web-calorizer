package com.vasileva.calorizer.service;

import com.vasileva.calorizer.exception.ItemExistsException;
import com.vasileva.calorizer.exception.ItemNotFoundException;
import com.vasileva.calorizer.exception.UserProfileNotFoundException;
import com.vasileva.calorizer.mapper.WineMapper;
import com.vasileva.calorizer.model.user.UserProfile;
import com.vasileva.calorizer.model.wine.Wine;
import com.vasileva.calorizer.model.wine.WineIn;
import com.vasileva.calorizer.model.wine.WineOut;
import com.vasileva.calorizer.model.wine.WineStatsRow;
import com.vasileva.calorizer.repository.UserProfileRepository;
import com.vasileva.calorizer.repository.WineRepository;
import com.vasileva.calorizer.util.ServiceHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import static com.vasileva.calorizer.util.ServiceHelper.ALLOWED_SORT_FIELDS;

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
    public Page<WineOut> getAllSortedByFieldWithPaginationAndSearch(String search,
                                                                    String brand,
                                                                    String field,
                                                                    Pageable pageable,
                                                                    String username) {
        String safeField = field != null && ALLOWED_SORT_FIELDS.contains(field)
                ? field : "createdAt";

        Pageable sortedPageable = ServiceHelper.sortByFieldWithPagination(safeField, pageable);

        String normalizedSearch = search == null ? "" : search.trim();
        String normalizedBrand = brand == null ? "" : brand.trim();

        Page<Wine> wines = wineRepository.findByFilters(
                username,
                normalizedSearch,
                normalizedBrand,
                sortedPageable);

        return wines.map(wineMapper::out);
    }

    public WineOut getWineById(Long id, String username) {
        return wineMapper.out(findOwnedWine(id, username));
    }

    @Transactional
    public WineOut updateWine(WineIn input, Long id, String username) {
        Wine updatedWine = findOwnedWine(id, username);
        if (!updatedWine.getName().equals(input.getName())) {

            boolean exists = wineRepository.existsByUserProfile_User_NameAndName(username, input.getName());

            if (exists) {
                throw new ItemExistsException(String.format("Wine with name=%s already exists", input.getName()));
            }
        }

        wineMapper.update(input, updatedWine);
        return wineMapper.out(wineRepository.save(updatedWine));
    }

    @Transactional
    public WineOut toggleFavorite(Long id, String username) {
        Wine wine = findOwnedWine(id, username);

        wine.setIsFavorite(!Boolean.TRUE.equals(wine.getIsFavorite()));
        wine.setUpdatedAt(LocalDateTime.now());

        return wineMapper.out(wineRepository.save(wine));
    }

    @Transactional(readOnly = true)
    public List<String> getBrands(String username) {
        Set<String> brands =
                new TreeSet<>(String.CASE_INSENSITIVE_ORDER);

        brands.addAll(
                wineRepository.findDistinctBrands(username)
        );

        return List.copyOf(brands);
    }

    @Transactional(readOnly = true)
    public List<WineStatsRow> getStatistics(String username) {
        return wineRepository.findStatisticsByUsername(username);
    }

    @Transactional
    public void deleteWineById(Long id, String username) {
        wineRepository.delete(findOwnedWine(id, username));
    }

    private Wine findOwnedWine(Long id, String username) {
        return wineRepository.findByIdAndUserProfile_User_Name(id, username)
                .orElseThrow(() -> new ItemNotFoundException(
                        String.format("Wine with id=%d not found", id)));
    }

}
