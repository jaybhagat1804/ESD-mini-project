package com.academicerp.placement.controller;

import com.academicerp.placement.dto.PlacementRequest;
import com.academicerp.placement.dto.PlacementResponse;
import com.academicerp.placement.service.PlacementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/** REST endpoints for placement offers (use case 8.4). Reads: any logged-in user; writes: ADMIN only. */
@RestController
@RequestMapping("/api/offers")
@RequiredArgsConstructor
public class PlacementController {

    private final PlacementService placementService;

    @GetMapping
    public ResponseEntity<List<PlacementResponse>> getAllOffers() {
        return ResponseEntity.ok(placementService.getAllOffers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PlacementResponse> getOffer(@PathVariable Integer id) {
        return ResponseEntity.ok(placementService.getOffer(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PlacementResponse> createOffer(@Valid @RequestBody PlacementRequest request) {
        PlacementResponse created = placementService.createOffer(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PlacementResponse> updateOffer(@PathVariable Integer id,
                                                         @Valid @RequestBody PlacementRequest request) {
        return ResponseEntity.ok(placementService.updateOffer(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteOffer(@PathVariable Integer id) {
        placementService.deleteOffer(id);
        return ResponseEntity.noContent().build();
    }
}
