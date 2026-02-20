package com.github.sandipan.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.sandipan.dto.request.CategoryReq;
import com.github.sandipan.model.Category;
import com.github.sandipan.repository.CategoryRepository;
import com.github.sandipan.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashSet;
import java.util.Optional;

import static org.mockito.Mockito.*;

@ContextConfiguration(classes = {ManageCatController.class, CategoryService.class})
@ExtendWith(SpringExtension.class)
class CategoryControllerTest {

    @MockBean
    private Clock clock;

    @Autowired
    private ManageCatController manageCatController;

    @MockBean
    private CategoryRepository categoryRepository;


    @Test
    void test_findById() throws Exception {
        LocalDateTime dateTime = LocalDate.of(2026, 2, 19).atStartOfDay();

        Category category = new Category();
        category.setId(123L);
        category.setName("Category");
        category.setOrdinal(1);

        when(clock.instant()).thenReturn(dateTime.atZone(ZoneId.of("UTC")).toInstant());
        when(categoryRepository.findById(any())).thenReturn(Optional.of(category));

        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.get("/api/v1/categories/{id}", 123L);
        MockMvcBuilders.standaloneSetup(manageCatController)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string(
                                "{\"timestamp\":1640995200000,\"message\":\"Success\",\"data\":{\"id\":123,\"name\":\"Category\",\"ordinal\":1}}"));
    }
    


    @Test
    void test_create_when_CategoryExists() throws Exception {
        LocalDateTime dateTime = LocalDate.of(2026, 2, 19).atStartOfDay();

        Category category = new Category();
        category.setId(123L);
        category.setName("Category");
        category.setOrdinal(1);
        category.setRecipes(new HashSet<>());

        when(clock.instant()).thenReturn(dateTime.atZone(ZoneId.of("UTC")).toInstant());
        when(categoryRepository.existsByNameIgnoreCase(any())).thenReturn(true);
        when(categoryRepository.save(any())).thenReturn(category);

        CategoryReq categoryRequest = new CategoryReq();
        categoryRequest.setId(123L);
        categoryRequest.setName("");
        categoryRequest.setOrdinal(1);
        String content = (new ObjectMapper()).writeValueAsString(categoryRequest);

        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.post("/api/v1/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content);
        ResultActions actualPerformResult = MockMvcBuilders.standaloneSetup(manageCatController)
                .build()
                .perform(requestBuilder);
        actualPerformResult.andExpect(MockMvcResultMatchers.status().is(400));
    }


    @Test
    void test_deleteById() throws Exception {
        LocalDateTime dateTime = LocalDate.of(2026, 2, 19).atStartOfDay();

        Category category = new Category();
        category.setId(123L);
        category.setName("Category");
        category.setOrdinal(1);
        category.setRecipes(new HashSet<>());
        Optional<Category> ofResult = Optional.of(category);

        when(clock.instant()).thenReturn(dateTime.atZone(ZoneId.of("UTC")).toInstant());
        when(categoryRepository.findById(any())).thenReturn(ofResult);

        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.delete("/api/v1/categories/{id}", 123L);
        MockMvcBuilders.standaloneSetup(manageCatController)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    @Test
    void test_update() throws Exception {
        LocalDateTime dateTime = LocalDate.of(2026,2, 19).atStartOfDay();

        Category category = new Category();
        category.setId(123L);
        category.setName("Category");
        category.setOrdinal(1);
        category.setRecipes(new HashSet<>());
        Optional<Category> ofResult = Optional.of(category);

        Category category1 = new Category();
        category1.setId(123L);
        category1.setName("Category");
        category1.setOrdinal(1);

        when(clock.instant()).thenReturn(dateTime.atZone(ZoneId.of("UTC")).toInstant());
        when(categoryRepository.existsByNameIgnoreCase(any())).thenReturn(false);
        when(categoryRepository.save(any())).thenReturn(category1);
        when(categoryRepository.findById(any())).thenReturn(ofResult);

        CategoryReq categoryRequest = new CategoryReq();
        categoryRequest.setId(123L);
        categoryRequest.setName("Category");
        categoryRequest.setOrdinal(1);

        String content = (new ObjectMapper()).writeValueAsString(categoryRequest);
        MockHttpServletRequestBuilder requestBuilder = MockMvcRequestBuilders.put("/api/v1/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(content);
        MockMvcBuilders.standaloneSetup(manageCatController)
                .build()
                .perform(requestBuilder)
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.content().contentType("application/json"))
                .andExpect(MockMvcResultMatchers.content()
                        .string("{\"timestamp\":1640995200000,\"message\":\"Success\",\"data\":{\"id\":123}}"));
    }
}

