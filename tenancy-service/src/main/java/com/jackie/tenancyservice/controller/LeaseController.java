package com.jackie.tenancyservice.controller;

import com.jackie.tenancyservice.dto.LeaseRequestDto;
import com.jackie.tenancyservice.dto.LeaseResponseDto;
import com.jackie.tenancyservice.service.LeaseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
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
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/leases")
@RequiredArgsConstructor
public class LeaseController {

    private final LeaseService leaseService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LeaseResponseDto> createLease(
            @Valid @RequestBody LeaseRequestDto request) {
        LeaseResponseDto created = leaseService.create(request);
        URI location = URI.create("/api/leases/" + created.getId());
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public ResponseEntity<List<LeaseResponseDto>> getLeases(
            @RequestParam(required = false) Long propertyId) {
        return ResponseEntity.ok(leaseService.getAll(propertyId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<LeaseResponseDto> getLease(@PathVariable Long id) {
        return ResponseEntity.ok(leaseService.getById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LeaseResponseDto> updateLease(
            @PathVariable Long id,
            @Valid @RequestBody LeaseRequestDto request) {
        return ResponseEntity.ok(leaseService.update(id, request));
    }

    @PatchMapping("/{id}/termination")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<LeaseResponseDto> terminateLease(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(leaseService.terminate(id, date));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteLease(@PathVariable Long id) {
        leaseService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
