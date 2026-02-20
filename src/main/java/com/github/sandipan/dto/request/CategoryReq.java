package com.github.sandipan.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Data Transfer Object for Category request
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CategoryReq {

    private Long id;

    @NotBlank
    private String name;

    @NotNull
    private Integer ordinal;
}
