package com.jackie.tenancyservice.service;

import com.jackie.tenancyservice.dto.TenantRequestDto;
import com.jackie.tenancyservice.dto.TenantResponseDto;
import com.jackie.tenancyservice.enums.TenantStatus;

import java.util.List;

public interface TenantService {

    TenantResponseDto create(TenantRequestDto request);

    List<TenantResponseDto> getAll(String query, TenantStatus status);

    TenantResponseDto getById(Long id);

    TenantResponseDto update(Long id, TenantRequestDto request);

    void delete(Long id);
}
