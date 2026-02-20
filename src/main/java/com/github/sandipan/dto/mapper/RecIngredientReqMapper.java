package com.github.sandipan.dto.mapper;

import com.github.sandipan.model.Ingredient;
import com.github.sandipan.model.Recipe;
import com.github.sandipan.model.RecipeIngredient;
import com.github.sandipan.model.Unit;

import java.math.BigDecimal;

/**
 * Mapper for RecipeIngredientRequest
 */
public class RecIngredientReqMapper {

    private RecIngredientReqMapper() {
    }

    /**
     * Maps RecipeIngredientRequest fields to a new RecipeIngredient
     *
     * @param recipe
     * @param ingredient
     * @param unit
     * @param amount
     * @return RecipeIngredient model
     */
    public static RecipeIngredient mapToEntity(Recipe recipe, Ingredient ingredient, Unit unit, BigDecimal amount) {
        return new RecipeIngredient(
                recipe,
                ingredient,
                unit,
                amount
        );
    }
}
