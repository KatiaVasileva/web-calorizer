package com.vasileva.calorizer.mapper;

import com.vasileva.calorizer.model.wine.Wine;
import com.vasileva.calorizer.model.wine.WineIn;
import com.vasileva.calorizer.model.wine.WineOut;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface WineMapper {
    @Mapping(target = "userProfileId", source = "userProfile.id")
    WineOut out(Wine wine);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "isFavorite", constant = "false")
    @Mapping(target = "userProfile", ignore = true)
    @Mapping(source = "wineType", target = "wineType")
    Wine in(WineIn wineIn);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "isFavorite", ignore = true)
    @Mapping(target = "updatedAt",
            expression = "java(java.time.LocalDateTime.now())"
    )
    @Mapping(target = "userProfile", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void update(WineIn wineIn, @MappingTarget Wine wine);
}
