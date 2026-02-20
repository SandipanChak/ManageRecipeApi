package com.github.sandipan.dto.mapper;

import com.github.sandipan.dto.request.CategoryReq;
import com.github.sandipan.model.Category;
import org.apache.commons.text.WordUtils;
import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.factory.Mappers;

/**
 * Mapper for CategoryReq
 */
@Mapper(componentModel = "spring")
public interface CategoryMapper {

    CategoryMapper MAPPER = Mappers.getMapper(CategoryMapper.class);

    Category toEntity(CategoryReq dto);

    CategoryReq toDto(Category entity);

    @AfterMapping
    default void capitalizeFully(@MappingTarget Category entity, CategoryReq dto) {
        entity.setName(WordUtils.capitalizeFully(dto.getName()));
    }
}
