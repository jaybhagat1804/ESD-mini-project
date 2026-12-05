package com.academicerp.placement.service;

import com.academicerp.placement.dto.PlacementRequest;
import com.academicerp.placement.dto.PlacementResponse;
import com.academicerp.placement.entity.*;
import com.academicerp.placement.exception.DuplicateResourceException;
import com.academicerp.placement.exception.InvalidRequestException;
import com.academicerp.placement.exception.ResourceNotFoundException;
import com.academicerp.placement.mapper.PlacementMapper;
import com.academicerp.placement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Business logic for creating, updating, deleting and reading placement offers. */
@Service
@RequiredArgsConstructor
public class PlacementService {

    private final PlacementRepository placementRepository;
    private final OrganisationRepository organisationRepository;
    private final DomainRepository domainRepository;
    private final SpecialisationRepository specialisationRepository;
    private final PlacementMapper mapper;

    @Transactional(readOnly = true)
    public List<PlacementResponse> getAllOffers() {
        return placementRepository.findAllByOrderByIdDesc().stream()
                .map(mapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public PlacementResponse getOffer(Integer id) {
        return mapper.toResponse(findOffer(id));
    }

    @Transactional
    public PlacementResponse createOffer(PlacementRequest request) {
        Organisation organisation = findOrganisation(request.organisationId());
        String profile = request.profile().trim();

        if (placementRepository.existsByOrganisationIdAndProfileIgnoreCase(organisation.getId(), profile)) {
            throw new DuplicateResourceException(
                    "An offer for profile '" + profile + "' already exists for " + organisation.getName());
        }

        Placement placement = new Placement();
        applyFields(placement, organisation, profile, request);
        addFilters(placement, request);

        return mapper.toResponse(placementRepository.save(placement));
    }

    @Transactional
    public PlacementResponse updateOffer(Integer id, PlacementRequest request) {
        Placement placement = findOffer(id);
        Organisation organisation = findOrganisation(request.organisationId());
        String profile = request.profile().trim();

        if (placementRepository.existsByOrganisationIdAndProfileIgnoreCaseAndIdNot(organisation.getId(), profile, id)) {
            throw new DuplicateResourceException(
                    "An offer for profile '" + profile + "' already exists for " + organisation.getName());
        }

        applyFields(placement, organisation, profile, request);

        // Delete old filters before inserting new ones, otherwise Hibernate's flush order
        // (inserts before deletes) would violate the unique (placement_id, domain_id) key.
        placement.clearFilters();
        placementRepository.flush();
        addFilters(placement, request);

        return mapper.toResponse(placementRepository.save(placement));
    }

    @Transactional
    public void deleteOffer(Integer id) {
        // filters are removed by cascade (JPA orphanRemoval + DB ON DELETE CASCADE)
        placementRepository.delete(findOffer(id));
    }

    // ------------------------------------------------------------------ helpers

    private Placement findOffer(Integer id) {
        return placementRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Offer", id));
    }

    private Organisation findOrganisation(Integer id) {
        return organisationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Organisation", id));
    }

    private void applyFields(Placement placement, Organisation organisation, String profile, PlacementRequest request) {
        placement.setOrganisation(organisation);
        placement.setProfile(profile);
        placement.setDescription(blankToNull(request.description()));
        placement.setIntake(request.intake());
        placement.setMinimumGrade(request.minimumGrade());
    }

    /** No domain / specialisation ids means the offer is open to all of them, so no rows are added. */
    private void addFilters(Placement placement, PlacementRequest request) {
        resolveAll(request.domainIds(), domainRepository::findAllById, Domain::getId, "Domain")
                .forEach(d -> placement.addFilter(PlacementFilter.forDomain(d)));
        resolveAll(request.specialisationIds(), specialisationRepository::findAllById, Specialisation::getId, "Specialisation")
                .forEach(s -> placement.addFilter(PlacementFilter.forSpecialisation(s)));
    }

    /**
     * Loads every entity for the given ids (duplicates ignored) and fails with a
     * 400 listing the ids that do not exist.
     */
    private <T> List<T> resolveAll(List<Integer> ids,
                                   Function<Set<Integer>, List<T>> finder,
                                   Function<T, Integer> idOf,
                                   String resource) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        Set<Integer> uniqueIds = new LinkedHashSet<>(ids);
        List<T> found = finder.apply(uniqueIds);

        if (found.size() != uniqueIds.size()) {
            Set<Integer> foundIds = found.stream().map(idOf).collect(Collectors.toSet());
            List<Integer> missing = uniqueIds.stream().filter(i -> !foundIds.contains(i)).toList();
            throw new InvalidRequestException(resource + "(s) not found: " + missing);
        }
        return found;
    }

    private static String blankToNull(String value) {
        return (value == null || value.isBlank()) ? null : value.trim();
    }
}
