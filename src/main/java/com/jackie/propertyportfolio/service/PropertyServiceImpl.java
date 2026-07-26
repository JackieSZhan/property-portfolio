package com.jackie.propertyportfolio.service;

import com.jackie.propertyportfolio.dto.PropertyRequestDto;
import com.jackie.propertyportfolio.dto.PropertyResponseDto;
import com.jackie.propertyportfolio.entity.Property;
import com.jackie.propertyportfolio.exception.DuplicateResourceException;
import com.jackie.propertyportfolio.exception.ResourceNotFoundException;
import com.jackie.propertyportfolio.repository.PropertyRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.ArrayList;
import java.util.List;
@Service
@RequiredArgsConstructor
public class PropertyServiceImpl implements PropertyService {

    private final PropertyRepository propertyRepository;

    @Override
    @Transactional
    public PropertyResponseDto createProperty(PropertyRequestDto request) {


        boolean exists = propertyRepository
                .existsByAddressIgnoreCaseAndCityIgnoreCaseAndStateIgnoreCaseAndZipCode(
                    request.getAddress(),
                    request.getCity(),
                    request.getState(),
                    request.getZipCode()
                );


       if(exists){
           throw new DuplicateResourceException("Property is already exists");
       }
        // Convert the request DTO into a Property entity
        Property property = Property.builder()
                .name(request.getName())
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState())
                .zipCode(request.getZipCode())
                .type(request.getType())
                .active(true)
                .build();

        return toResponseDto(propertyRepository.save(property));
    }

    @Override
    public PropertyResponseDto getPropertyById(Long id) {
        Property property = findPropertyOrThrow(id);
        return toResponseDto(property);
    }

    @Override
    public List<PropertyResponseDto> getAllProperties() {
        return new ArrayList<PropertyResponseDto>(
                propertyRepository.findAll().stream()
                .map(this::toResponseDto)
                .toList()
        );
    }

    @Override
    public List<PropertyResponseDto> searchProperties(String keyword) {
        if(keyword == null || keyword.isBlank()){
            throw new IllegalArgumentException(
                    "Search key cannot be blank");
        }
        return propertyRepository.searchByKeyword(keyword).stream()
                .map(this::toResponseDto)
                .toList();
    }

    @Override
    public PropertyResponseDto updateProperty(PropertyRequestDto request, Long id) {

        Property property = findPropertyOrThrow(id);

        boolean exists = propertyRepository
                .existsByAddressIgnoreCaseAndCityIgnoreCaseAndStateIgnoreCaseAndZipCodeAndIdNot(
                    request.getAddress(),
                    request.getCity(),
                    request.getState(),
                    request.getZipCode(),
                    id
                );

        if(exists){
            throw new DuplicateResourceException("Property is already exists");
        }

        property.setName(request.getName());
        property.setAddress(request.getAddress());
        property.setCity(request.getCity());
        property.setState(request.getState());
        property.setZipCode(request.getZipCode());
        property.setType(request.getType());

        return toResponseDto(propertyRepository.save(property));
    }

    @Override
    public void deleteProperty(Long id) {
        propertyRepository.delete(findPropertyOrThrow(id));
    }

    @Override
    public PropertyResponseDto updatePropertyStatus(Long id, Boolean active) {
        Property property = findPropertyOrThrow(id);
        property.setActive(active);
        return toResponseDto(propertyRepository.save(property));
    }

    private Property findPropertyOrThrow(Long id) {
        return propertyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found with id: " + id));
    }


    public PropertyResponseDto toResponseDto(Property property) {

        return PropertyResponseDto.builder()
                .id(property.getId())
                .name(property.getName())
                .address(property.getAddress())
                .city(property.getCity())
                .state(property.getState())
                .zipCode(property.getZipCode())
                .type(property.getType())
                .active(property.getActive())
                .build();
    }
}
