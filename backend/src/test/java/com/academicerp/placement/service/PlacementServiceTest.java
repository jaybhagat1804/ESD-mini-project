package com.academicerp.placement.service;

import com.academicerp.placement.dto.DomainResponse;
import com.academicerp.placement.dto.PlacementRequest;
import com.academicerp.placement.dto.PlacementResponse;
import com.academicerp.placement.dto.SpecialisationResponse;
import com.academicerp.placement.exception.DuplicateResourceException;
import com.academicerp.placement.exception.InvalidRequestException;
import com.academicerp.placement.exception.ResourceNotFoundException;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Runs against the local academic_erp database (seeded by insert_data.sql).
 * Every test is rolled back, so the data is left untouched.
 */
@SpringBootTest
@Transactional
class PlacementServiceTest {

    @Autowired
    private PlacementService placementService;

    @Autowired
    private LookupService lookupService;

    @Autowired
    private Validator validator;

    private Integer orgId(String name) {
        return lookupService.getOrganisations().stream()
                .filter(o -> o.name().equals(name)).findFirst().orElseThrow().id();
    }

    private List<Integer> allDomainIds() {
        return lookupService.getDomains().stream().map(DomainResponse::id).toList();
    }

    private List<Integer> allSpecialisationIds() {
        return lookupService.getSpecialisations().stream().map(SpecialisationResponse::id).toList();
    }

    private PlacementRequest request(String org, String profile, BigDecimal grade,
                                     List<Integer> domains, List<Integer> specs) {
        return new PlacementRequest(orgId(org), profile, "desc", 10, grade, domains, specs);
    }

    @Test
    void createOffer_withNoConstraints_isOpenToAll() {
        PlacementResponse offer = placementService.createOffer(
                request("Microsoft", "Intern", null, null, List.of()));

        assertThat(offer.id()).isNotNull();
        assertThat(offer.minimumGrade()).isNull();
        assertThat(offer.domains()).isEmpty();
        assertThat(offer.specialisations()).isEmpty();
    }

    @Test
    void createOffer_withMultipleConstraints_ignoresDuplicateIds() {
        List<Integer> domains = allDomainIds().subList(0, 2);
        List<Integer> specs = allSpecialisationIds().subList(0, 3);

        PlacementResponse offer = placementService.createOffer(request("Microsoft", "SDE",
                new BigDecimal("7.25"), List.of(domains.get(0), domains.get(1), domains.get(0)), specs));

        assertThat(offer.domains()).extracting(DomainResponse::id).containsExactlyInAnyOrderElementsOf(domains);
        assertThat(offer.specialisations()).hasSize(3);
        assertThat(offer.minimumGrade()).isEqualByComparingTo("7.25");
    }

    @Test
    void createOffer_unknownOrganisation_throwsNotFound() {
        PlacementRequest req = new PlacementRequest(99999, "SDE", null, 5, null, null, null);
        assertThatThrownBy(() -> placementService.createOffer(req))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("Organisation with id 99999");
    }

    @Test
    void createOffer_unknownDomain_throwsInvalidRequestListingIds() {
        PlacementRequest req = request("Microsoft", "SDE", null, List.of(allDomainIds().get(0), 99998, 99999), null);
        assertThatThrownBy(() -> placementService.createOffer(req))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("[99998, 99999]");
    }

    @Test
    void createOffer_sameProfileForSameOrganisation_throwsDuplicate() {
        // "Software Engineer" at Google is seeded by insert_data.sql
        PlacementRequest req = request("Google", "  software engineer ", null, null, null);
        assertThatThrownBy(() -> placementService.createOffer(req))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void updateOffer_replacesConstraints_includingReusedDomain() {
        List<Integer> domains = allDomainIds();
        PlacementResponse created = placementService.createOffer(
                request("Microsoft", "SDE", null, List.of(domains.get(0), domains.get(1)), null));

        PlacementResponse updated = placementService.updateOffer(created.id(),
                request("Microsoft", "SDE II", new BigDecimal("8"), List.of(domains.get(1)), allSpecialisationIds().subList(0, 1)));

        assertThat(updated.profile()).isEqualTo("SDE II");
        assertThat(updated.domains()).extracting(DomainResponse::id).containsExactly(domains.get(1));
        assertThat(updated.specialisations()).hasSize(1);
    }

    @Test
    void deleteOffer_thenGet_throwsNotFound() {
        PlacementResponse created = placementService.createOffer(request("Microsoft", "Temp", null, null, null));
        placementService.deleteOffer(created.id());

        assertThatThrownBy(() -> placementService.getOffer(created.id()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void requestValidation_rejectsBadInput() {
        PlacementRequest bad = new PlacementRequest(null, " ", null, 0, new BigDecimal("10.5"), null, null);

        assertThat(validator.validate(bad))
                .extracting(v -> v.getPropertyPath().toString())
                .containsExactlyInAnyOrder("organisationId", "profile", "intake", "minimumGrade");
    }
}
