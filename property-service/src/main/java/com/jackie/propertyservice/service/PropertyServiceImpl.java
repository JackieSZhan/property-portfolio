package com.jackie.propertyservice.service;

import com.jackie.propertyservice.aop.LogExecutionTime;
import com.jackie.propertyservice.dto.PropertyRequestDto;
import com.jackie.propertyservice.dto.PropertyResponseDto;
import com.jackie.propertyservice.entity.Property;
import com.jackie.propertyservice.exception.DuplicateResourceException;
import com.jackie.propertyservice.exception.ResourceNotFoundException;
import com.jackie.propertyservice.repository.PropertyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class PropertyServiceImpl implements PropertyService {

    private final PropertyRepository propertyRepository;

    @Override
    @Transactional
    @LogExecutionTime
    public PropertyResponseDto create(PropertyRequestDto request) {
        if (addressExists(request)) {
            throw new DuplicateResourceException("Property already exists at this address");
        }

        Property property = Property.builder()
                .name(request.getName())
                .address(request.getAddress())
                .city(request.getCity())
                .state(request.getState().toUpperCase(Locale.ROOT))
                .zipCode(request.getZipCode())
                .type(request.getType())
                .status(true)
                .build();

        return toResponse(propertyRepository.save(property));
    }

    @Override
    @Transactional(readOnly = true)
    @LogExecutionTime
    public PropertyResponseDto getById(Long id) {
        return toResponse(findById(id));
    }

    @Override
    @Transactional(readOnly = true)
    @LogExecutionTime
    public List<PropertyResponseDto> getAll() {
        return propertyRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    @LogExecutionTime
    public List<PropertyResponseDto> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("Search keyword cannot be blank");
        }

        return propertyRepository.searchByKeyword(keyword.trim()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    @LogExecutionTime
    public PropertyResponseDto update(Long id, PropertyRequestDto request) {
        Property property = findById(id);

        boolean addressBelongsToAnotherProperty =
                propertyRepository.existsByAddressIgnoreCaseAndCityIgnoreCaseAndStateIgnoreCaseAndZipCodeAndIdNot(
                        request.getAddress(),
                        request.getCity(),
                        request.getState(),
                        request.getZipCode(),
                        id
                );

        if (addressBelongsToAnotherProperty) {
            throw new DuplicateResourceException("Property already exists at this address");
        }

        property.setName(request.getName());
        property.setAddress(request.getAddress());
        property.setCity(request.getCity());
        property.setState(request.getState().toUpperCase(Locale.ROOT));
        property.setZipCode(request.getZipCode());
        property.setType(request.getType());

        return toResponse(propertyRepository.save(property));
    }

    @Override
    @Transactional
    @LogExecutionTime
    public PropertyResponseDto updateStatus(Long id, Boolean status) {
        Property property = findById(id);
        property.setStatus(status);
        return toResponse(propertyRepository.save(property));
    }

    @Override
    @Transactional
    @LogExecutionTime
    public void delete(Long id) {
        propertyRepository.delete(findById(id));
    }

    private boolean addressExists(PropertyRequestDto request) {
        return propertyRepository.existsByAddressIgnoreCaseAndCityIgnoreCaseAndStateIgnoreCaseAndZipCode(
                request.getAddress(),
                request.getCity(),
                request.getState(),
                request.getZipCode()
        );
    }

    private Property findById(Long id) {
        return propertyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found with id: " + id));
    }

    private PropertyResponseDto toResponse(Property property) {
        return PropertyResponseDto.builder()
                .id(property.getId())
                .name(property.getName())
                .address(property.getAddress())
                .city(property.getCity())
                .state(property.getState())
                .zipCode(property.getZipCode())
                .type(property.getType())
                .status(property.getStatus())
                .build();
    }
}
