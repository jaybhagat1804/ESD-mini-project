package com.academicerp.placement.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * A placement offer. Eligibility constraints (domains / specialisations) are
 * stored as {@link PlacementFilter} rows; no rows of a kind means "open to all".
 * A null {@code minimumGrade} means there is no grade criteria.
 */
@Entity
@Table(name = "placement")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Placement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "organisation_id", nullable = false)
    private Organisation organisation;

    @Column(name = "profile", nullable = false, length = 100)
    private String profile;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "intake", nullable = false)
    private Integer intake;

    @Column(name = "minimum_grade", precision = 4, scale = 2)
    private BigDecimal minimumGrade;

    @OneToMany(mappedBy = "placement", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<PlacementFilter> filters = new ArrayList<>();

    public void addFilter(PlacementFilter filter) {
        filter.setPlacement(this);
        filters.add(filter);
    }

    public void clearFilters() {
        filters.forEach(f -> f.setPlacement(null));
        filters.clear();
    }
}
