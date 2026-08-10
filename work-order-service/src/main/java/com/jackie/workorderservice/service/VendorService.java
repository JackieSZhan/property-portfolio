package com.jackie.workorderservice.service;

import com.jackie.workorderservice.dto.VendorRequestDto;
import com.jackie.workorderservice.dto.VendorResponseDto;

import java.util.List;

public interface VendorService {
    VendorResponseDto create(VendorRequestDto request);

    List<VendorResponseDto> getAll();

    VendorResponseDto getById(Long id);

    VendorResponseDto update(Long id, VendorRequestDto request);

    void delete(Long id);
}
