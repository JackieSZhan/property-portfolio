package com.jackie.tenancyservice.controller;

import com.jackie.tenancyservice.dto.TenantRequestDto;
import com.jackie.tenancyservice.dto.TenantResponseDto;
import com.jackie.tenancyservice.enums.TenantStatus;
import com.jackie.tenancyservice.service.TenantService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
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
@RequestMapping("/api/tenants")
@RequiredArgsConstructor
public class TenantController {

    private final TenantService tenantService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TenantResponseDto> createTenant(
            @Valid @RequestBody TenantRequestDto request) {
        TenantResponseDto created = tenantService.create(request);
        URI location = URI.create("/api/tenants/" + created.getId());
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public ResponseEntity<List<TenantResponseDto>> getTenants(
            @RequestParam(required = false, name = "q") String query,
            @RequestParam(required = false) TenantStatus status) {
        return ResponseEntity.ok(tenantService.getAll(query, status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TenantResponseDto> getTenant(@PathVariable Long id) {
        return ResponseEntity.ok(tenantService.getById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<TenantResponseDto> updateTenant(
            @PathVariable Long id,
            @Valid @RequestBody TenantRequestDto request) {
        return ResponseEntity.ok(tenantService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteTenant(@PathVariable Long id) {
        tenantService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
