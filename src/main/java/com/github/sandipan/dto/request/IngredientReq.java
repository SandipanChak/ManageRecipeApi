package com.github.sandipan.dto.request;

import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

/**
 * Data Transfer Object for Ingredient request
 */
@Data
@NoArgsConstructor
public class IngredientReq {

    private Long id;

    @NotBlank
    private String name;

    public IngredientReq(String name) {
        this.id = 0L;
        this.name = name;
    }
}
