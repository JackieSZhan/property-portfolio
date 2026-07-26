package com.jackie.propertyportfolio.service;

import com.jackie.propertyportfolio.dto.PropertyRequestDto;
import com.jackie.propertyportfolio.dto.PropertyResponseDto;

import java.util.List;

public interface PropertyService {

    PropertyResponseDto createProperty(PropertyRequestDto request);

    PropertyResponseDto getPropertyById(Long id);

    List<PropertyResponseDto> getAllProperties();

    List<PropertyResponseDto>   searchProperties(String keyword);

    PropertyResponseDto updateProperty(PropertyRequestDto request, Long id);

    void deleteProperty(Long id);

    PropertyResponseDto updatePropertyStatus(Long id, Boolean active);

}
