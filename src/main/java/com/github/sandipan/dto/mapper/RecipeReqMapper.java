package com.github.sandipan.dto.mapper;

import com.github.sandipan.dto.request.RecipeRequest;
import com.github.sandipan.model.Recipe;
import org.apache.commons.text.WordUtils;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

/**
 * Mapper for RecipeRequest
 */
@Mapper(componentModel = "spring")
public interface RecipeReqMapper {

    RecipeReqMapper MAPPER = Mappers.getMapper(RecipeReqMapper.class);

    Recipe toEntity(RecipeRequest dto);

    RecipeRequest toDto(Recipe entity);

    @AfterMapping
    default void getCapitalizedTitle(@MappingTarget Recipe entity, RecipeRequest dto) {
        entity.setTitle(WordUtils.capitalizeFully(dto.getTitle()));
    }
}
