package com.academicerp.placement.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "domains")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Domain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "domain_id")
    private Integer id;

    @Column(name = "program", nullable = false, length = 100)
    private String program;

    @Column(name = "batch", nullable = false)
    private Integer batch;

    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @Column(name = "qualification")
    private String qualification;
}
