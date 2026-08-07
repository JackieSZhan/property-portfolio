package com.jackie.propertyservice.service;

import com.jackie.propertyservice.aop.LogExecutionTime;
import com.jackie.propertyservice.dto.UnitRequestDto;
import com.jackie.propertyservice.dto.UnitResponseDto;
import com.jackie.propertyservice.entity.Property;
import com.jackie.propertyservice.entity.Unit;
import com.jackie.propertyservice.exception.DuplicateResourceException;
import com.jackie.propertyservice.exception.ResourceNotFoundException;
import com.jackie.propertyservice.repository.PropertyRepository;
import com.jackie.propertyservice.repository.UnitRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UnitServiceImpl implements UnitService {

    private final UnitRepository unitRepository;
    private final PropertyRepository propertyRepository;

    @Override
    @Transactional
    @LogExecutionTime
    public UnitResponseDto create(Long propertyId, UnitRequestDto request) {
        Property property = findProperty(propertyId);
        String unitName = request.getUnit().trim();

        if (unitRepository.existsByPropertyIdAndUnitIgnoreCase(propertyId, unitName)) {
            throw new DuplicateResourceException(
                    "Unit " + unitName + " already exists for property id: " + propertyId
            );
        }

        Unit unit = Unit.builder()
                .unit(unitName)
                .property(property)
                .vacant(true)
                .build();

        return toResponse(unitRepository.save(unit));
    }

    @Override
    @Transactional(readOnly = true)
    @LogExecutionTime
    public UnitResponseDto getById(Long id) {
        return toResponse(findUnit(id));
    }

    @Override
    @Transactional(readOnly = true)
    @LogExecutionTime
    public List<UnitResponseDto> getByProperty(Long propertyId) {
        if (!propertyRepository.existsById(propertyId)) {
            throw new ResourceNotFoundException("Property not found with id: " + propertyId);
        }

        return unitRepository.findByPropertyIdOrderByUnitAsc(propertyId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional
    @LogExecutionTime
    public UnitResponseDto update(Long id, UnitRequestDto request) {
        Unit unit = findUnit(id);
        String unitName = request.getUnit().trim();
        Long propertyId = unit.getProperty().getId();

        if (unitRepository.existsByPropertyIdAndUnitIgnoreCaseAndIdNot(propertyId, unitName, id)) {
            throw new DuplicateResourceException(
                    "Unit " + unitName + " already exists for property id: " + propertyId
            );
        }

        unit.setUnit(unitName);
        return toResponse(unitRepository.save(unit));
    }

    @Override
    @Transactional
    @LogExecutionTime
    public UnitResponseDto updateVacancy(Long id, Boolean vacant) {
        Unit unit = findUnit(id);
        unit.setVacant(vacant);
        return toResponse(unitRepository.save(unit));
    }

    @Override
    @Transactional
    @LogExecutionTime
    public void delete(Long id) {
        unitRepository.delete(findUnit(id));
    }

    private Property findProperty(Long propertyId) {
        return propertyRepository.findById(propertyId)
                .orElseThrow(() -> new ResourceNotFoundException("Property not found with id: " + propertyId));
    }

    private Unit findUnit(Long id) {
        return unitRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Unit not found with id: " + id));
    }

    private UnitResponseDto toResponse(Unit unit) {
        return UnitResponseDto.builder()
                .id(unit.getId())
                .unit(unit.getUnit())
                .vacant(unit.getVacant())
                .propertyId(unit.getProperty().getId())
                .propertyName(unit.getProperty().getName())
                .build();
    }
}
