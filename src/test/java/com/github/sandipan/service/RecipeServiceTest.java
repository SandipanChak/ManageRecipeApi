package com.github.sandipan.service;

import com.github.sandipan.common.filter.SearchRequest;
import com.github.sandipan.dto.mapper.RecipeReqMapper;
import com.github.sandipan.dto.mapper.RecipeReqMapperImpl;
import com.github.sandipan.dto.request.RecipeIngredientRequest;
import com.github.sandipan.dto.request.RecipeRequest;
import com.github.sandipan.dto.request.RecipeSearchRequest;
import com.github.sandipan.dto.response.CommandResponse;
import com.github.sandipan.dto.response.RecipeResponse;
import com.github.sandipan.exception.ElementAlreadyExistsException;
import com.github.sandipan.exception.NoSuchElementFoundException;
import com.github.sandipan.model.*;
import com.github.sandipan.repository.CategoryRepository;
import com.github.sandipan.repository.IngredientRepository;
import com.github.sandipan.repository.RecipeRepository;
import com.github.sandipan.repository.UnitRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.apache.commons.text.WordUtils.capitalizeFully;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

/**
 * Recipe Test for RecipeService methods
 */
@ExtendWith(MockitoExtension.class)
class RecipeServiceTest {

    @InjectMocks
    private RecipeService service;

    @Mock
    private RecipeRepository recipeRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private IngredientRepository ingredientRepository;

    @Mock
    private UnitRepository unitRepository;

    @Spy
    public RecipeReqMapper RecipeReqMapper = new RecipeReqMapperImpl();

    @Captor
    private ArgumentCaptor<Recipe> recipeCaptor;

    /**
     * Method under test: {@link RecipeService#findById(Long)}
     */
    @Test
    void findById_should_throw_NoSuchElementFoundException_when_RecipeIsNotFound() {
        when(recipeRepository.findById(101L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementFoundException.class, () -> {
            service.findById(101L);
        });

        verify(recipeRepository).findById(101L);
    }

    /**
     * Method under test: {@link RecipeService#findById(Long)}
     */
    @ParameterizedTest
    @CsvFileSource(resources = "/data/recipes.csv")
    void findById_should_return_RecipeResponse_when_RecipeIsFound(Long id, String title, String description, Integer prepTime,
                                                                  Integer cookTime, Integer servings, String instructions,
                                                                  String difficulty, String healthLabel) {
        Category category = new Category(201L, "Category", 1);
        Recipe recipe = new Recipe();
        recipe.setId(id);
        recipe.setTitle(title);
        recipe.setDescription(description);
        recipe.setPrepTime(prepTime);
        recipe.setCookTime(cookTime);
        recipe.setServings(servings);
        recipe.setInstructions(instructions);
        recipe.setDifficulty(Difficulty.valueOf(difficulty));
        recipe.setHealthLabel(HealthLabel.valueOf(healthLabel));
        recipe.setCategory(category);

        when(recipeRepository.findById(id)).thenReturn(Optional.of(recipe));

        RecipeResponse result = service.findById(id);

        assertEquals(id, result.getId());
        assertEquals(title, result.getTitle());
        assertEquals(description, result.getDescription());
        assertEquals(prepTime, result.getPrepTime());
        assertEquals(cookTime, result.getCookTime());
        assertEquals(servings, result.getServings());
        assertEquals(instructions, result.getInstructions());
        verify(recipeRepository).findById(id);
    }

    /**
     * Method under test: {@link RecipeService#findAll(SearchRequest)}
     */
    @Test
    void findAll_should_throw_NoSuchElementFoundException_when_NoRecipeIsFound() {
        SearchRequest request = new SearchRequest();

        when(recipeRepository.findAll((Specification<Recipe>) any(), (Pageable) any()))
                .thenReturn(new PageImpl<>(new ArrayList<>()));

        assertThrows(NoSuchElementFoundException.class, () -> service.findAll(request));

        verify(recipeRepository).findAll((Specification<Recipe>) any(), (Pageable) any());
    }


    /**
     * Method under test: {@link RecipeService#create(RecipeRequest)}
     */
    @Test
    void create_should_throw_NoSuchElementFoundException_when_UnitIsNotFound() {
        Category category = new Category(201L, "Category", 1);
        Recipe recipe = new Recipe();
        recipe.setId(101L);
        recipe.setTitle("Title");
        recipe.setDescription("Description");
        recipe.setPrepTime(30);
        recipe.setCookTime(45);
        recipe.setServings(6);
        recipe.setInstructions("Instructions");
        recipe.setDifficulty(Difficulty.EASY);
        recipe.setHealthLabel(HealthLabel.GLUTEN_FREE);
        recipe.setCategory(category);

        Unit unit = new Unit(301L, "Unit");

        RecipeIngredientRequest recipeIngredient = new RecipeIngredientRequest();
        recipeIngredient.setIngredientId(0L);
        recipeIngredient.setIngredientName("Ingredient");
        List<RecipeIngredientRequest> recipeIngredients = new ArrayList<>();
        recipeIngredients.add(recipeIngredient);
        recipeIngredient.setUnitId(unit.getId());

        RecipeRequest request = new RecipeRequest();
        request.setCategoryId(category.getId());
        request.setRecipeIngredients(recipeIngredients);

        when(categoryRepository.findById(category.getId())).thenReturn(Optional.of(category));
        when(ingredientRepository.existsByNameIgnoreCase("Ingredient")).thenReturn(false);
        when(unitRepository.findById(unit.getId())).thenReturn(Optional.empty());

        assertThrows(NoSuchElementFoundException.class, () -> service.create(request));

        verify(recipeRepository, never()).save(any());
    }

    /**
     * Method under test: {@link RecipeService#create(RecipeRequest)}
     */
    @ParameterizedTest
    @CsvFileSource(resources = "/data/recipes.csv")
    void create_should_returnCommandResponseWithGivenIngredient_when_IngredientIsFound(Long id, String title, String description, Integer prepTime,
                                                                                       Integer cookTime, Integer servings, String instructions,
                                                                                       String difficulty, String healthLabel) {
        Category category = new Category(201L, "Category", 1);
        Unit unit = new Unit(301L, "Unit");
        Ingredient ingredient = new Ingredient(401L, "Ingredient");

        RecipeIngredientRequest recipeIngredient = new RecipeIngredientRequest();
        recipeIngredient.setAmount(BigDecimal.valueOf(250));
        recipeIngredient.setUnitId(unit.getId());
        recipeIngredient.setIngredientId(ingredient.getId());
        List<RecipeIngredientRequest> recipeIngredients = Collections.singletonList(recipeIngredient);

        RecipeRequest request = new RecipeRequest();
        request.setId(id);
        request.setTitle(title);
        request.setDescription(description);
        request.setPrepTime(prepTime);
        request.setCookTime(cookTime);
        request.setServings(servings);
        request.setInstructions(instructions);
        request.setDifficulty(Difficulty.valueOf(difficulty));
        request.setHealthLabel(HealthLabel.valueOf(healthLabel));
        request.setCategoryId(category.getId());
        request.setRecipeIngredients(recipeIngredients);


        when(categoryRepository.findById(category.getId())).thenReturn(Optional.of(category));
        when(ingredientRepository.findById(ingredient.getId())).thenReturn(Optional.of(ingredient));
        when(unitRepository.findById(unit.getId())).thenReturn(Optional.of(unit));

        verify(ingredientRepository, never()).existsByNameIgnoreCase(any());

        CommandResponse result = service.create(request);
        verify(recipeRepository).save(recipeCaptor.capture());
        Recipe capturedRecipe = recipeCaptor.getValue();

        assertEquals(id, result.getId());
        assertEquals(capitalizeFully(title), capturedRecipe.getTitle());
        assertEquals(description, capturedRecipe.getDescription());
        assertEquals(prepTime, capturedRecipe.getPrepTime());
        assertEquals(cookTime, capturedRecipe.getCookTime());
        assertEquals(servings, capturedRecipe.getServings());
        assertEquals(instructions, capturedRecipe.getInstructions());
        verify(recipeRepository).save(capturedRecipe);
        verify(ingredientRepository, never()).save(any());
    }


    /**
     * Method under test: {@link RecipeService#deleteById(Long)}
     */
    @Test
    void deleteById_should_throw_NoSuchElementFoundException_when_RecipeNotExists() {
        when(recipeRepository.findById(101L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementFoundException.class, () -> service.deleteById(101L));
    }

}
