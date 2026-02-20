package com.github.sandipan.dto.request;

import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * Data Transfer Object for RecipeIngredient request
 */
@Data
@NoArgsConstructor
public class RecipeIngredientRequest {

    private Long recipeId;

    private Long ingredientId;

    private String ingredientName;

    @NotNull
    private Long unitId;

    @NotNull
    private BigDecimal amount;
}
