package com.github.sandipan.service;

import com.github.sandipan.common.filter.SearchRequest;
import com.github.sandipan.common.filter.QuerySpecification;
import com.github.sandipan.dto.mapper.IngredientReqMapper;
import com.github.sandipan.dto.request.IngredientReq;
import com.github.sandipan.dto.response.CommandResponse;
import com.github.sandipan.dto.response.IngredientResponse;
import com.github.sandipan.exception.ElementAlreadyExistsException;
import com.github.sandipan.exception.NoSuchElementFoundException;
import com.github.sandipan.model.Ingredient;
import com.github.sandipan.repository.IngredientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.github.sandipan.common.ApplicationConstants.*;
import static org.apache.commons.text.WordUtils.capitalizeFully;

/**
 * Service used for adding, updating, removing and fetching ingredients
 */
@Slf4j(topic = "IngredientService")
@Service
@RequiredArgsConstructor
public class IngredientService {

    private final IngredientRepository ingredientRepository;
    private final IngredientReqMapper IngredientReqMapper;

    /**
     * Fetches an ingredient by the given id
     *
     * @param id
     * @return
     */
    public IngredientResponse findById(Long id) {
        return ingredientRepository.findById(id)
                .map(IngredientResponse::new)
                .orElseThrow(() -> {
                    log.error(NOT_FOUND_INGREDIENT);
                    return new NoSuchElementFoundException(NOT_FOUND_INGREDIENT);
                });
    }

    /**
     * Fetches all ingredients based on the given filter parameters
     *
     * @param request
     * @return Paginated ingredient data
     */
    @Transactional(readOnly = true)
    public Page<IngredientResponse> findAll(SearchRequest request) {
        final QuerySpecification<Ingredient> specification = new QuerySpecification<>(request);
        final Pageable pageable = QuerySpecification.getPageable(request.getPage(), request.getSize());
        final Page<IngredientResponse> ingredients = ingredientRepository.findAll(specification, pageable)
                .map(IngredientResponse::new);
        if (ingredients.isEmpty()) {
            log.error(NOT_FOUND_RECORD);
            throw new NoSuchElementFoundException(NOT_FOUND_RECORD);
        }
        return ingredients;
    }

    /**
     * Creates a new ingredient using the given request parameters
     *
     * @param request
     * @return
     */
    public CommandResponse create(IngredientReq request) {
        if (ingredientRepository.existsByNameIgnoreCase(request.getName())) {
            log.error(ALREADY_EXISTS_INGREDIENT);
            throw new ElementAlreadyExistsException(ALREADY_EXISTS_INGREDIENT);
        }
        final Ingredient ingredient = IngredientReqMapper.toEntity(request);
        ingredientRepository.save(ingredient);
        return CommandResponse.builder().id(ingredient.getId()).build();
    }

    /**
     * Updates ingredient using the given request parameters
     *
     * @param request
     * @return
     */
    public CommandResponse update(IngredientReq request) {
        final Ingredient ingredient = ingredientRepository.findById(request.getId())
                .orElseThrow(() -> {
                    log.error(NOT_FOUND_INGREDIENT);
                    return new NoSuchElementFoundException(NOT_FOUND_INGREDIENT);
                });

        if (ingredientRepository.existsByNameIgnoreCase(request.getName())) {
            log.error(ALREADY_EXISTS_INGREDIENT);
            throw new ElementAlreadyExistsException(ALREADY_EXISTS_INGREDIENT);
        }
        ingredient.setName(capitalizeFully(request.getName()));
        ingredientRepository.save(ingredient);
        return CommandResponse.builder().id(ingredient.getId()).build();
    }

    /**
     * Deletes ingredient by the given id
     *
     * @param id
     * @return
     */
    public void deleteById(Long id) {
        final Ingredient ingredient = ingredientRepository.findById(id)
                .orElseThrow(() -> {
                    log.error(NOT_FOUND_INGREDIENT);
                    return new NoSuchElementFoundException(NOT_FOUND_INGREDIENT);
                });
        if(ingredient.getId()!= null)
          ingredientRepository.delete(ingredient);
         else throw new NoSuchElementFoundException("element does not exists");
    }
}
