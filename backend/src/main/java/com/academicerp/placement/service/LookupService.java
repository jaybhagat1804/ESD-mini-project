package com.academicerp.placement.service;

import com.academicerp.placement.dto.DomainResponse;
import com.academicerp.placement.dto.OrganisationResponse;
import com.academicerp.placement.dto.SpecialisationResponse;
import com.academicerp.placement.mapper.PlacementMapper;
import com.academicerp.placement.repository.DomainRepository;
import com.academicerp.placement.repository.OrganisationRepository;
import com.academicerp.placement.repository.SpecialisationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Read-only data for the offer form drop-downs. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LookupService {

    private final OrganisationRepository organisationRepository;
    private final DomainRepository domainRepository;
    private final SpecialisationRepository specialisationRepository;
    private final PlacementMapper mapper;

    public List<OrganisationResponse> getOrganisations() {
        return organisationRepository.findAll(Sort.by("name")).stream().map(mapper::toResponse).toList();
    }

    public List<DomainResponse> getDomains() {
        return domainRepository.findAll(Sort.by("program", "batch")).stream().map(mapper::toResponse).toList();
    }

    public List<SpecialisationResponse> getSpecialisations() {
        return specialisationRepository.findAll(Sort.by("name")).stream().map(mapper::toResponse).toList();
    }
}
