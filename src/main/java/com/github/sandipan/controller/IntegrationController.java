package com.github.sandipan.controller;

import com.github.sandipan.dto.request.RecipeIngredientRequest;
import com.github.sandipan.dto.response.ApiResponse;
import com.github.sandipan.dto.response.CommandResponse;
import com.github.sandipan.service.RecipeIngredientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Clock;
import java.time.Instant;

import static com.github.sandipan.common.ApplicationConstants.SUCCESS;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class IntegrationController {

    private final Clock clock;
    private final RecipeIngredientService recipeIngredientService;

    /**
     * Adds ingredient to a recipe
     *
     * @return id of the recipe to which ingredient is added
     */
    @PostMapping("/recipeIngredients")
    public ResponseEntity<ApiResponse<CommandResponse>> addIngredientToRecipe(
            @Valid @RequestBody RecipeIngredientRequest request) {
        final CommandResponse response = recipeIngredientService.addIngredientToRecipe(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(new ApiResponse<>(Instant.now(clock).toEpochMilli(), SUCCESS, response));
    }

    /**
     * Removes ingredient from a recipe by recipeId and ingredientId if exists (check in service class)
     *
     * @return id of the recipe from which ingredient is removed
     */
    @DeleteMapping("/recipeIngredients/recipes/{recipeId}/ingredients/{ingredientId}")
    public ResponseEntity<ApiResponse<Void>> removeIngredientFromRecipe(
            @PathVariable long recipeId, @PathVariable long ingredientId) {
        recipeIngredientService.removeIngredientFromRecipe(recipeId, ingredientId);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .build();
    }
}
