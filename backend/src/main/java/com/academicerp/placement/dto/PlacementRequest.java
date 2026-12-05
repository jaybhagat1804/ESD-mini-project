package com.academicerp.placement.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * Input for creating / updating an offer.
 * Empty or missing {@code domainIds} / {@code specialisationIds} = open to all.
 * Missing {@code minimumGrade} = no grade criteria.
 */
public record PlacementRequest(

        @NotNull(message = "Organisation is required")
        Integer organisationId,

        @NotBlank(message = "Profile is required")
        @Size(max = 100, message = "Profile must be at most 100 characters")
        String profile,

        @Size(max = 1000, message = "Description must be at most 1000 characters")
        String description,

        @NotNull(message = "Maximum intake is required")
        @Min(value = 1, message = "Maximum intake must be at least 1")
        @Max(value = 1000, message = "Maximum intake must be at most 1000")
        Integer intake,

        @DecimalMin(value = "0.0", message = "Minimum grade must be between 0 and 10")
        @DecimalMax(value = "10.0", message = "Minimum grade must be between 0 and 10")
        @Digits(integer = 2, fraction = 2, message = "Minimum grade can have at most 2 decimal places")
        BigDecimal minimumGrade,

        List<@NotNull(message = "Domain id cannot be null") Integer> domainIds,

        List<@NotNull(message = "Specialisation id cannot be null") Integer> specialisationIds
) {
}
