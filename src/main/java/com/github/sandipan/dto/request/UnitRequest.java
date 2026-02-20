package com.github.sandipan.dto.request;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

/**
 * Data Transfer Object for Unit request
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UnitRequest {

    private Long id;

    @NotBlank
    private String name;
}
