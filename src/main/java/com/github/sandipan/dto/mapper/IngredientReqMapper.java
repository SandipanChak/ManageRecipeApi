package com.github.sandipan.dto.mapper;

import com.github.sandipan.dto.request.IngredientReq;
import com.github.sandipan.model.Ingredient;
import org.apache.commons.text.WordUtils;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

/**
 * Mapper for IngredientReq
 */
@Mapper(componentModel = "spring")
public interface IngredientReqMapper {

    IngredientReqMapper MAPPER = Mappers.getMapper(IngredientReqMapper.class);

    Ingredient toEntity(IngredientReq dto);

    IngredientReq toDto(Ingredient entity);

    @AfterMapping
    default void capitalizeFully(@MappingTarget Ingredient entity, IngredientReq dto) {
        entity.setName(WordUtils.capitalizeFully(dto.getName()));
    }
}
