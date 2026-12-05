package com.academicerp.placement.dto;

import java.math.BigDecimal;
import java.util.List;

public record PlacementResponse(
        Integer id,
        OrganisationResponse organisation,
        String profile,
        String description,
        Integer intake,
        BigDecimal minimumGrade,
        List<DomainResponse> domains,
        List<SpecialisationResponse> specialisations
) {
}
