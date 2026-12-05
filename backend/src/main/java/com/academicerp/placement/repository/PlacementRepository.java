package com.academicerp.placement.repository;

import com.academicerp.placement.entity.Placement;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlacementRepository extends JpaRepository<Placement, Integer> {

    /** Fetch offers with organisation and filters in one query (avoids N+1). */
    @EntityGraph(attributePaths = {"organisation", "filters", "filters.domain", "filters.specialisation"})
    List<Placement> findAllByOrderByIdDesc();

    @EntityGraph(attributePaths = {"organisation", "filters", "filters.domain", "filters.specialisation"})
    Optional<Placement> findWithDetailsById(Integer id);

    boolean existsByOrganisationIdAndProfileIgnoreCase(Integer organisationId, String profile);

    boolean existsByOrganisationIdAndProfileIgnoreCaseAndIdNot(Integer organisationId, String profile, Integer id);
}
