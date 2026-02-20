package com.github.sandipan.service;

import com.github.sandipan.common.filter.QueryRequest;
import com.github.sandipan.common.filter.QuerySpecification;
import com.github.sandipan.dto.mapper.CategoryMapper;
import com.github.sandipan.dto.request.CategoryReq;
import com.github.sandipan.dto.response.CategoryResponse;
import com.github.sandipan.dto.response.CommandResponse;
import com.github.sandipan.exception.ElementAlreadyExistsException;
import com.github.sandipan.exception.NoSuchElementFoundException;
import com.github.sandipan.model.Category;
import com.github.sandipan.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.github.sandipan.common.ApplicationConstants.*;
import static org.apache.commons.text.WordUtils.capitalizeFully;

/**
 * Service used for adding, updating, removing and fetching categories
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper CategoryMapper;

    /**
     * Fetches a category by the given id
     *
     * @param id
     * @return
     */
    public CategoryResponse findById(Long id) {
        return categoryRepository.findById(id)
                .map(CategoryResponse::new)
                .orElseThrow(() -> {
                    log.error(NOT_FOUND_CATEGORY);
                    return new NoSuchElementFoundException(NOT_FOUND_CATEGORY);
                });
    }

    /**
     * Fetches all categories based on the given filter parameters
     *
     * @param request
     * @return Paginated category data
     */
    @Transactional(readOnly = true)
    public Page<CategoryResponse> findAll(QueryRequest request) {
        final QuerySpecification<Category> specification = new QuerySpecification<>(request);
        final Pageable pageable = QuerySpecification.getPageable(request.getPage(), request.getSize());
        final Page<CategoryResponse> categories = categoryRepository.findAll(specification, pageable)
                .map(CategoryResponse::new);
        if (categories.isEmpty()) {
            log.error(NOT_FOUND_RECORD);
            throw new NoSuchElementFoundException(NOT_FOUND_RECORD);
        }
        return categories;
    }

    /**
     * Creates a new category using the given request parameters
     *
     * @param request
     * @return
     */
    public CommandResponse create(CategoryReq request) {
        if (categoryRepository.existsByNameIgnoreCase(request.getName())) {
            log.error(ALREADY_EXISTS_CATEGORY);
            throw new ElementAlreadyExistsException(ALREADY_EXISTS_CATEGORY);
        }
        final Category category = CategoryMapper.toEntity(request);
        categoryRepository.save(category);
        return CommandResponse.builder().id(category.getId()).build();
    }

    /**
     * Updates category using the given request parameters
     *
     * @param request
     * @return
     */
    public CommandResponse update(CategoryReq request) {
        final Category category = categoryRepository.findById(request.getId())
                .orElseThrow(() -> {
                    log.error(NOT_FOUND_CATEGORY);
                    return new NoSuchElementFoundException(NOT_FOUND_CATEGORY);
                });

        if (categoryRepository.existsByNameIgnoreCase(request.getName())) {
            log.error(ALREADY_EXISTS_CATEGORY);
            throw new ElementAlreadyExistsException(ALREADY_EXISTS_CATEGORY);
        }
        category.setName(capitalizeFully(request.getName()));
        categoryRepository.save(category);
        return CommandResponse.builder().id(category.getId()).build();
    }

    /**
     * Deletes category by the given id if exists
     *
     * @param id
     * @return
     */
    public void deleteById(Long id) {
        final Category category = categoryRepository.findById(id)
                .orElseThrow(() -> {
                    log.error(NOT_FOUND_CATEGORY);
                    return new NoSuchElementFoundException(NOT_FOUND_CATEGORY);
                });
        if(category.getId() != null)
         categoryRepository.delete(category);
        else throw new NoSuchElementFoundException("element does not exists");
    }
}
