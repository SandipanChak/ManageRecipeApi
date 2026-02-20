package com.github.sandipan.service;

import com.github.sandipan.common.filter.SearchRequest;
import com.github.sandipan.dto.mapper.CategoryMapper;
import com.github.sandipan.dto.mapper.CategoryMapperImpl;
import com.github.sandipan.dto.request.CategoryReq;
import com.github.sandipan.exception.ElementAlreadyExistsException;
import com.github.sandipan.exception.NoSuchElementFoundException;
import com.github.sandipan.model.Category;
import com.github.sandipan.repository.CategoryRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.apache.commons.text.WordUtils.capitalizeFully;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit Test for CategoryService methods
 */
@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @InjectMocks
    private CategoryService service;

    @Mock
    private CategoryRepository categoryRepository;

    @Spy
    public CategoryMapper CategoryMapper = new CategoryMapperImpl();

    @Captor
    private ArgumentCaptor<Category> categoryCaptor;

    /**
     * Method under test: {@link CategoryService#findById(Long)}
     */
    @Test
    void findById_should_throw_NoSuchElementFoundException_when_CategoryIsNotFound() {
        when(categoryRepository.findById(101L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementFoundException.class, () -> {
            service.findById(101L);
        });

        verify(categoryRepository).findById(101L);
    }

    /**
     * Method under test: {@link CategoryService#findById(Long)}
     */
      /**
     * Method under test: {@link CategoryService#update(CategoryReq)}
     */
    @Test
    void update_should_throw_NoSuchElementFoundException_when_CategoryNotExists() {
        CategoryReq request = new CategoryReq(101L, "Category", 1);

        when(categoryRepository.findById(request.getId())).thenReturn(Optional.empty());

        assertThrows(NoSuchElementFoundException.class, () -> service.update(request));

        verify(categoryRepository, never()).existsByNameIgnoreCase(any());
        verify(categoryRepository, never()).save(any());
    }

    /**
     * Method under test: {@link CategoryService#update(CategoryReq)}
     */
    @Test
    void update_should_throw_ElementAlreadyExistsException_when_CategoryExists() {
        CategoryReq request = new CategoryReq(101L, "Category", 1);

        when(categoryRepository.findById(request.getId())).thenReturn(Optional.of(new Category()));
        when(categoryRepository.existsByNameIgnoreCase(request.getName())).thenReturn(true);

        assertThrows(ElementAlreadyExistsException.class, () -> service.update(request));

        verify(categoryRepository, never()).save(any());
    }

    /**
     * Method under test: {@link CategoryService#update(CategoryReq)}
     */
    @ParameterizedTest
    @CsvFileSource(resources = "/data/categories.csv")
    void update_should_return_CommandResponse_when_CategoryNotExists(Long id, String name, Integer ordinal) {
        CategoryReq request = new CategoryReq(id, name, ordinal);
        Category category = new Category(id, name, ordinal);

        when(categoryRepository.findById(request.getId())).thenReturn(Optional.of(category));
        when(categoryRepository.existsByNameIgnoreCase(request.getName())).thenReturn(false);

        service.update(request);
        verify(categoryRepository).save(categoryCaptor.capture());
        Category capturedCategory = categoryCaptor.getValue();

        assertEquals(id, capturedCategory.getId());
        assertEquals(capitalizeFully(name), capturedCategory.getName());
        assertEquals(ordinal, capturedCategory.getOrdinal());
        verify(categoryRepository).save(capturedCategory);
    }

    /**
     * Method under test: {@link CategoryService#deleteById(Long)}
     */
    @Test
    void deleteById_should_throw_NoSuchElementFoundException_when_CategoryNotExists() {
        when(categoryRepository.findById(101L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementFoundException.class, () -> service.deleteById(101L));

    }

}
