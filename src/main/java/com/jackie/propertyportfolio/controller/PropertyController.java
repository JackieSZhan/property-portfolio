package com.jackie.propertyportfolio.controller;

import com.jackie.propertyportfolio.dto.PropertyRequestDto;
import com.jackie.propertyportfolio.dto.PropertyResponseDto;
import com.jackie.propertyportfolio.service.PropertyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/properties")
public class PropertyController {
    private final PropertyService propertyService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PropertyResponseDto> createProperty(@RequestBody @Valid PropertyRequestDto request) {

        PropertyResponseDto response =
                propertyService.createProperty(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);

    }

    @GetMapping("/{id}")
    public ResponseEntity<PropertyResponseDto> getPropertyById(@PathVariable Long id) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(propertyService.getPropertyById(id));
    }

   @GetMapping("/search")
    public ResponseEntity<List<PropertyResponseDto>> getPropertyByKeyword(@RequestParam String keyword) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(propertyService.searchProperties(keyword));
   }

    @GetMapping
    public ResponseEntity<List<PropertyResponseDto>> getAllProperties() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(propertyService.getAllProperties());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PropertyResponseDto> updateProperty(@PathVariable Long id, @Valid @RequestBody PropertyRequestDto request) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(propertyService.updateProperty(request, id));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PropertyResponseDto> updatePropertyStatus(@PathVariable Long id, @RequestParam Boolean status) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(propertyService.updatePropertyStatus(id, status)
                );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deletePropertyById(@PathVariable Long id) {
        propertyService.deleteProperty(id);
        return ResponseEntity.noContent().build();
    }

}
