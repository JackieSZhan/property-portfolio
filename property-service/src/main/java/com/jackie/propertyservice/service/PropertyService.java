package com.jackie.propertyservice.service;

import com.jackie.propertyservice.dto.PropertyRequestDto;
import com.jackie.propertyservice.dto.PropertyResponseDto;

import java.util.List;

public interface PropertyService {

    PropertyResponseDto create(PropertyRequestDto request);

    PropertyResponseDto getById(Long id);

    List<PropertyResponseDto> getAll();

    List<PropertyResponseDto> search(String keyword);

    PropertyResponseDto update(Long id, PropertyRequestDto request);

    PropertyResponseDto updateStatus(Long id, Boolean status);

    void delete(Long id);
}
