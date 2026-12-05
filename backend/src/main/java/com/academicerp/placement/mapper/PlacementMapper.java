package com.academicerp.placement.mapper;

import com.academicerp.placement.dto.*;
import com.academicerp.placement.entity.*;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/** Converts entities to response DTOs. */
@Component
public class PlacementMapper {

    public PlacementResponse toResponse(Placement placement) {
        List<DomainResponse> domains = placement.getFilters().stream()
                .map(PlacementFilter::getDomain)
                .filter(Objects::nonNull)
                .map(this::toResponse)
                .sorted(Comparator.comparing(DomainResponse::program))
                .toList();

        List<SpecialisationResponse> specialisations = placement.getFilters().stream()
                .map(PlacementFilter::getSpecialisation)
                .filter(Objects::nonNull)
                .map(this::toResponse)
                .sorted(Comparator.comparing(SpecialisationResponse::name))
                .toList();

        return new PlacementResponse(
                placement.getId(),
                toResponse(placement.getOrganisation()),
                placement.getProfile(),
                placement.getDescription(),
                placement.getIntake(),
                placement.getMinimumGrade(),
                domains,
                specialisations
        );
    }

    public OrganisationResponse toResponse(Organisation organisation) {
        return new OrganisationResponse(organisation.getId(), organisation.getName(), organisation.getAddress());
    }

    public DomainResponse toResponse(Domain domain) {
        return new DomainResponse(domain.getId(), domain.getProgram(), domain.getBatch());
    }

    public SpecialisationResponse toResponse(Specialisation specialisation) {
        return new SpecialisationResponse(specialisation.getId(), specialisation.getCode(), specialisation.getName());
    }
}
