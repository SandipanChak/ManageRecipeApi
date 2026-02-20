package com.github.sandipan.service;

import com.github.sandipan.common.filter.QueryRequest;
import com.github.sandipan.common.filter.QuerySpecification;
import com.github.sandipan.dto.mapper.RecipeReqMapper;
import com.github.sandipan.dto.request.RecipeRequest;
import com.github.sandipan.dto.request.RecipeSearchRequest;
import com.github.sandipan.dto.response.CategoryResponse;
import com.github.sandipan.dto.response.CommandResponse;
import com.github.sandipan.dto.response.RecipeIngredientResponse;
import com.github.sandipan.dto.response.RecipeResponse;
import com.github.sandipan.exception.ElementAlreadyExistsException;
import com.github.sandipan.exception.NoSuchElementFoundException;
import com.github.sandipan.model.*;
import com.github.sandipan.repository.CategoryRepository;
import com.github.sandipan.repository.IngredientRepository;
import com.github.sandipan.repository.RecipeRepository;
import com.github.sandipan.repository.UnitRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.github.sandipan.common.ApplicationConstants.*;
import static org.apache.commons.text.WordUtils.capitalizeFully;

/**
 * Service used for adding, updating, removing and fetching recipes
 */
@Slf4j(topic = "RecipeService")
@Service
@RequiredArgsConstructor
public class RecipeService {

    private final RecipeRepository recipeRepository;
    private final CategoryRepository categoryRepository;
    private final IngredientRepository ingredientRepository;
    private final UnitRepository unitRepository;
    private final RecipeReqMapper RecipeReqMapper;

    /**
     * Fetches a recipe by the given id
     *
     * @param id
     * @return
     */
    @Transactional(readOnly = true)
    public RecipeResponse findById(Long id) {
        return recipeRepository.findById(id)
                .map(recipe -> new RecipeResponse(
                        recipe,
                        new CategoryResponse(recipe.getCategory()),
                        recipe.getRecipeIngredients().stream().map(RecipeIngredientResponse::new).toList()))
                .orElseThrow(() -> {
                    log.error(NOT_FOUND_RECIPE);
                    return new NoSuchElementFoundException(NOT_FOUND_RECIPE);
                });
    }

    /**
     * Fetches all recipes based on the given recipe filter parameters
     *
     * @param request
     * @return Paginated recipe data
     */
    @Transactional(readOnly = true)
    public Page<RecipeResponse> findAll( QueryRequest request) {
        final QuerySpecification<Recipe> specification = new QuerySpecification<>(request);
        final Pageable pageable = QuerySpecification.getPageable(request.getPage(), request.getSize());
        final Page<RecipeResponse> recipes = recipeRepository.findAll(specification, pageable)
                .map(recipe -> new RecipeResponse(
                        recipe,
                        new CategoryResponse(recipe.getCategory()),
                        recipe.getRecipeIngredients().stream().map(RecipeIngredientResponse::new).toList()));
        if (recipes.isEmpty()) {
            log.error(NOT_FOUND_RECORD);
            throw new NoSuchElementFoundException(NOT_FOUND_RECORD);
        }
        return recipes;
    }

    /**
     * Search recipes based on the given recipe and ingredient parameters
     *
     * @param request
     * @return Recipe list
     */
    @Transactional(readOnly = true)
    public List<RecipeResponse> search(RecipeSearchRequest request) {
        final List<RecipeResponse> recipes = recipeRepository.search(
                        request.getIsVegetarian(),
                        request.getServings(),
                        request.getIngredientIn(),
                        request.getIngredientEx(),
                        request.getText()).stream()
                .map(recipe -> new RecipeResponse(
                        recipe,
                        new CategoryResponse(recipe.getCategory()),
                        recipe.getRecipeIngredients().stream().map(RecipeIngredientResponse::new).toList()))
                .toList();
        if (recipes.isEmpty()) {
            log.error(NOT_FOUND_RECORD);
            throw new NoSuchElementFoundException(NOT_FOUND_RECORD);
        }
        return recipes;
    }

    /**
     * Creates a new recipe and ingredients belonging to the recipe using the given request parameters
     *
     * @param request
     * @return
     */
    @Transactional
    public CommandResponse create(RecipeRequest request) {
        final Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> {
                    log.error(NOT_FOUND_CATEGORY);
                    return new NoSuchElementFoundException(NOT_FOUND_CATEGORY);
                });
        final Recipe recipe = RecipeReqMapper.toEntity(request);
        recipe.setCategory(category);

        request.getRecipeIngredients().stream()
                .forEach(recipeIngredient -> {
                    final Ingredient ingredient;
                    if (recipeIngredient.getIngredientId() != 0) {
                        ingredient = ingredientRepository.findById(recipeIngredient.getIngredientId())
                                .orElseThrow(() -> {
                                    log.error(NOT_FOUND_INGREDIENT);
                                    return new NoSuchElementFoundException(NOT_FOUND_INGREDIENT);
                                });
                    } else {
                        // check if the new ingredient is already defined before
                        if (ingredientRepository.existsByNameIgnoreCase(recipeIngredient.getIngredientName())) {
                            log.error(String.format(ALREADY_EXISTS_INGREDIENT, recipeIngredient.getIngredientId()));
                            throw new ElementAlreadyExistsException(String.format(ALREADY_EXISTS_INGREDIENT, recipeIngredient.getIngredientId()));
                        }
                        ingredient = ingredientRepository.save(new Ingredient(0L, recipeIngredient.getIngredientName()));
                    }
                    final Unit unit = unitRepository.findById(recipeIngredient.getUnitId())
                            .orElseThrow(() -> {
                                log.error(NOT_FOUND_UNIT);
                                return new NoSuchElementFoundException(NOT_FOUND_UNIT);
                            });
                    recipe.addRecipeIngredient(new RecipeIngredient(recipe, ingredient, unit, recipeIngredient.getAmount()));
                });
        recipeRepository.save(recipe);
        return CommandResponse.builder().id(recipe.getId()).build();
    }

    /**
     * Updates recipe using the given request parameters
     *
     * @param request
     * @return
     */
    @Transactional
    // for adding/removing ingredients for a current recipe, use RecipeIngredientService methods
    public CommandResponse update(RecipeRequest request) {
        final Recipe recipe = recipeRepository.findById(request.getId())
                .orElseThrow(() -> {
                    log.error(NOT_FOUND_RECIPE);
                    return new NoSuchElementFoundException(NOT_FOUND_RECIPE);
                });

        final Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> {
                    log.error(NOT_FOUND_CATEGORY);
                    return new NoSuchElementFoundException(NOT_FOUND_CATEGORY);
                });

        recipe.setTitle(capitalizeFully(request.getTitle()));
        recipe.setDescription(request.getDescription());
        recipe.setPrepTime(request.getPrepTime());
        recipe.setCookTime(request.getCookTime());
        recipe.setServings(request.getServings());
        recipe.setInstructions(request.getInstructions());
        recipe.setDifficulty(request.getDifficulty());
        recipe.setHealthLabel(request.getHealthLabel());
        recipe.setCategory(category);
        recipeRepository.save(recipe);
        return CommandResponse.builder().id(recipe.getId()).build();
    }

    /**
     * Deletes recipe by the given id
     *
     * @param id
     * @return
     */
    public void deleteById(Long id) {
        //check if exists, then delete

        final Recipe recipe = recipeRepository.findById(id)
                .orElseThrow(() -> {
                    log.error(NOT_FOUND_RECIPE);
                    return new NoSuchElementFoundException(NOT_FOUND_RECIPE);
                });
        if(recipe.getId()!= null)
         recipeRepository.delete(recipe);
        else throw new NoSuchElementFoundException("element does not exists");
    }
}
