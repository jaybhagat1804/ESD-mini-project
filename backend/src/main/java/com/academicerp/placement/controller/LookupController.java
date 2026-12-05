package com.academicerp.placement.controller;

import com.academicerp.placement.dto.DomainResponse;
import com.academicerp.placement.dto.OrganisationResponse;
import com.academicerp.placement.dto.SpecialisationResponse;
import com.academicerp.placement.service.LookupService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Drop-down data for the offer form. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LookupController {

    private final LookupService lookupService;

    @GetMapping("/organisations")
    public ResponseEntity<List<OrganisationResponse>> getOrganisations() {
        return ResponseEntity.ok(lookupService.getOrganisations());
    }

    @GetMapping("/domains")
    public ResponseEntity<List<DomainResponse>> getDomains() {
        return ResponseEntity.ok(lookupService.getDomains());
    }

    @GetMapping("/specialisations")
    public ResponseEntity<List<SpecialisationResponse>> getSpecialisations() {
        return ResponseEntity.ok(lookupService.getSpecialisations());
    }
}
