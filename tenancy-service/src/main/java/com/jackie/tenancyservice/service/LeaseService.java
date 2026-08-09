package com.jackie.tenancyservice.service;

import com.jackie.tenancyservice.dto.LeaseRequestDto;
import com.jackie.tenancyservice.dto.LeaseResponseDto;

import java.time.LocalDate;
import java.util.List;

public interface LeaseService {

    LeaseResponseDto create(LeaseRequestDto request);

    List<LeaseResponseDto> getAll(Long propertyId);

    LeaseResponseDto getById(Long id);

    LeaseResponseDto update(Long id, LeaseRequestDto request);

    LeaseResponseDto terminate(Long id, LocalDate terminatedOn);

    void delete(Long id);
}
