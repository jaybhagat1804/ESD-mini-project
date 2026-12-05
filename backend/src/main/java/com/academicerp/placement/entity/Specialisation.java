package com.academicerp.placement.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "specialisation")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Specialisation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "specialisation_id")
    private Integer id;

    @Column(name = "code", nullable = false, unique = true, length = 20)
    private String code;

    @Column(name = "name", nullable = false, length = 100)
    private String name;

    @Column(name = "description")
    private String description;

    @Column(name = "year")
    private Integer year;

    @Column(name = "credits_required")
    private Integer creditsRequired;
}
