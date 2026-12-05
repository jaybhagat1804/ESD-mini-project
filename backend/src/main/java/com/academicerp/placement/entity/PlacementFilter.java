package com.academicerp.placement.entity;

import jakarta.persistence.*;
import lombok.*;

/**
 * One eligibility constraint of a placement offer.
 * Exactly one of {@code domain} / {@code specialisation} is set (enforced by a DB CHECK).
 */
@Entity
@Table(name = "placement_filter")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PlacementFilter {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "placement_id", nullable = false)
    private Placement placement;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "domain_id")
    private Domain domain;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "specialisation_id")
    private Specialisation specialisation;

    public static PlacementFilter forDomain(Domain domain) {
        return PlacementFilter.builder().domain(domain).build();
    }

    public static PlacementFilter forSpecialisation(Specialisation specialisation) {
        return PlacementFilter.builder().specialisation(specialisation).build();
    }
}
