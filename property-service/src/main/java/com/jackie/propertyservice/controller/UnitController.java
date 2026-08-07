package com.jackie.propertyservice.controller;

import com.jackie.propertyservice.dto.UnitRequestDto;
import com.jackie.propertyservice.dto.UnitResponseDto;
import com.jackie.propertyservice.service.UnitService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class UnitController {

    private final UnitService unitService;

    @PostMapping("/properties/{propertyId}/units")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UnitResponseDto> createUnit(
            @PathVariable Long propertyId,
            @Valid @RequestBody UnitRequestDto request) {
        UnitResponseDto created = unitService.create(propertyId, request);
        URI location = URI.create("/api/units/" + created.getId());
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/properties/{propertyId}/units")
    public ResponseEntity<List<UnitResponseDto>> getUnitsByProperty(@PathVariable Long propertyId) {
        return ResponseEntity.ok(unitService.getByProperty(propertyId));
    }

    @GetMapping("/units/{id}")
    public ResponseEntity<UnitResponseDto> getUnitById(@PathVariable Long id) {
        return ResponseEntity.ok(unitService.getById(id));
    }

    @PutMapping("/units/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UnitResponseDto> updateUnit(
            @PathVariable Long id,
            @Valid @RequestBody UnitRequestDto request) {
        return ResponseEntity.ok(unitService.update(id, request));
    }

    @PatchMapping("/units/{id}/vacancy")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UnitResponseDto> updateUnitVacancy(
            @PathVariable Long id,
            @RequestParam Boolean vacant) {
        return ResponseEntity.ok(unitService.updateVacancy(id, vacant));
    }

    @DeleteMapping("/units/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteUnit(@PathVariable Long id) {
        unitService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
