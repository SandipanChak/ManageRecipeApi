package com.github.sandipan.validator;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Class for building validation message
 */
@Getter
@AllArgsConstructor
public class Violation {

    private final String fieldName;
    private final String message;
}
