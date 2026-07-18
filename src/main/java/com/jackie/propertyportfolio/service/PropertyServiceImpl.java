package com.jackie.propertyportfolio.service;

import com.jackie.propertyportfolio.dto.PropertyRequestDto;
import com.jackie.propertyportfolio.dto.PropertyResponseDto;
import com.jackie.propertyportfolio.entity.Property;
import com.jackie.propertyportfolio.repository.PropertyRepository;


import java.net.URI;
import java.util.List;

public class PropertyServiceImpl implements PropertyService {

    private PropertyRepository propertyRepository;

    @Override
    public PropertyResponseDto createProperty(PropertyRequestDto request) {
        String address = request.getAddress1() +
                        request.getAddress2() +
                        request.getAddress1() +
                        request.getZipCode();

//        propertyRepository.(address).ifPresent(existing -> {
//
//                });
        return null;
    }

    @Override
    public PropertyResponseDto getPropertyById(Long id) {
        return null;
    }

    @Override
    public List<PropertyResponseDto> getAllProperties() {
        return List.of();
    }

    @Override
    public PropertyResponseDto updateProperty(PropertyRequestDto request, Long id) {
        return null;
    }

    @Override
    public void deleteProperty(Long id) {

    }

    @Override
    public PropertyResponseDto updatePropertyStatus(Long id, Boolean active) {
        return null;
    }

    public PropertyResponseDto toResponseDto(Property property) {
        return null;

    }
}
