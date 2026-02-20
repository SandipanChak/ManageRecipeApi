package com.github.sandipan.validator;

import com.github.sandipan.dto.request.RecipeRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.github.sandipan.dto.request.RecipeIngredientRequest;
import com.github.sandipan.util.StringUtils;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

/**
 * Validates the ingredients in the RecipeRequest. If the request contains duplicate ingredients returns error
 */
@RequiredArgsConstructor
public class IngredientValidator implements ConstraintValidator<ValidIngredient, RecipeRequest> {

    private final StringUtils stringUtils;

    @Override
    public void initialize(ValidIngredient constraintAnnotation) {
    }

    @Override
    public boolean isValid(RecipeRequest request, ConstraintValidatorContext context) {
        return stringUtils.areAllUnique(request.getRecipeIngredients().stream().map(RecipeIngredientRequest::getIngredientId).toList());
    }
}
