package com.github.sandipan.common;

import org.springframework.beans.factory.annotation.Value;

import java.time.format.DateTimeFormatter;

/**
 * Constant variables used in the project. A private constructor is added to prevent instantiation.
 */
public final class ApplicationConstants {

    private ApplicationConstants() {
    }

    @Value("${spring.jackson.date-format}")
    private static String dateFormat;

    public static final String TRACE = "trace";
    public static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(dateFormat);


    public static final String SUCCESS = "Success";
    public static final String VALIDATION_ERROR = "Validation error. Check 'errors' field for details";
    public static final String METHOD_ARGUMENT_NOT_VALID = "MethodArgumentNotValid exception";
    public static final String NOT_FOUND = "Requested element is not found";
    public static final String NOT_FOUND_RECORD = "Not found any record";
    public static final String NOT_FOUND_CATEGORY = "Requested category is not found";
    public static final String NOT_FOUND_INGREDIENT = "Requested ingredient is not found";
    public static final String NOT_FOUND_RECIPE = "Requested recipe is not found";
    public static final String NOT_FOUND_UNIT = "Requested unit is not found";
    public static final String ALREADY_EXISTS = "Requested element already exists";
    public static final String ALREADY_EXISTS_CATEGORY = "Requested category already exists";
    public static final String ALREADY_EXISTS_INGREDIENT = "Requested ingredient already exists (IngredientId: %d)";
    public static final String ALREADY_EXISTS_UNIT = "Requested unit already exists";
    public static final String NOT_VALIDATED_ELEMENT = "Failed to validate the input";
    public static final String NOT_VALIDATED_INGREDIENT = "There are duplicate ingredients for the given recipe";
}
