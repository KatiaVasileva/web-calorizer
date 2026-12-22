package com.vasileva.calorizer.controller;

import com.vasileva.calorizer.model.wine.WineIn;
import com.vasileva.calorizer.model.wine.WineOut;
import com.vasileva.calorizer.service.WineService;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/wines")
@AllArgsConstructor
public class WineController {

    private final WineService wineService;

    @GetMapping
    public Page<WineOut> getAllBySearch(@RequestParam(defaultValue = "") String search,
                                        @RequestParam(defaultValue = "createdAt") String field,
                                        @PageableDefault Pageable pageable) {
        return wineService.getAllSortedByFieldWithPaginationAndSearch(search, field, pageable);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WineOut addWine(@RequestBody @Valid WineIn input, Authentication authentication) {
        String username = authentication.getName();
        return wineService.addWine(input, username);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public WineOut updateWine(@RequestBody @Valid WineIn input, @PathVariable Long id) {
        return wineService.updateWine(input, id);
    }

    @PatchMapping("/{id}/favorite")
    public WineOut toggleFavorite(@PathVariable Long id) {
        return wineService.toggleFavorite(id);
    }

    @GetMapping("/{id}")
    public WineOut getWineById(@PathVariable Long id) {
        return wineService.getWineById(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteWineById(@PathVariable Long id) {
        wineService.deleteWineById(id);
    }
}
