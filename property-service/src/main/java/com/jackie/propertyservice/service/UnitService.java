package com.jackie.propertyservice.service;

import com.jackie.propertyservice.dto.UnitRequestDto;
import com.jackie.propertyservice.dto.UnitResponseDto;

import java.util.List;

public interface UnitService {

    UnitResponseDto create(Long propertyId, UnitRequestDto request);

    UnitResponseDto getById(Long id);

    List<UnitResponseDto> getByProperty(Long propertyId);

    UnitResponseDto update(Long id, UnitRequestDto request);

    UnitResponseDto updateVacancy(Long id, Boolean vacant);

    void delete(Long id);
}
