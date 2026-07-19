package com.jackie.propertyportfolio.service;

import com.jackie.propertyportfolio.dto.PropertyRequestDto;
import com.jackie.propertyportfolio.dto.PropertyResponseDto;
import com.jackie.propertyportfolio.entity.Property;
import com.jackie.propertyportfolio.repository.PropertyRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;
@Service
@RequiredArgsConstructor
public class PropertyServiceImpl implements PropertyService {

    private final PropertyRepository propertyRepository;

    @Override
    @Transactional
    public PropertyResponseDto createProperty(PropertyRequestDto request) {
        // 1. Convert the request DTO into a Property entity
        Property property = Property.builder()
                .name(request.getName())
                .address1(request.getAddress1())
                .address2(request.getAddress2())
                .city(request.getCity())
                .state(request.getState())
                .zipCode(request.getZipCode())
                .type(request.getType())
                .active(true)
                .build();


        // 2. Save the entity to the database
        Property savedProperty = propertyRepository.save(property);

        // 3. Convert the saved entity into a response DTO
        PropertyResponseDto responseDto = toResponseDto(savedProperty);

        // 4. Return the response to the controller
        return responseDto;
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

        return PropertyResponseDto.builder()
                .id(property.getId())
                .name(property.getName())
                .address1(property.getAddress1())
                .address2(property.getAddress2())
                .city(property.getCity())
                .state(property.getState())
                .zipCode(property.getZipCode())
                .type(property.getType())
                .active(property.getActive())
                .build();
    }
}
