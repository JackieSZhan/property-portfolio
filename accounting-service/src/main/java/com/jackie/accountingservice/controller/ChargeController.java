package com.jackie.accountingservice.controller;

import com.jackie.accountingservice.dto.ChargeRequestDto;
import com.jackie.accountingservice.dto.ChargeResponseDto;
import com.jackie.accountingservice.enums.AccountingStatus;
import com.jackie.accountingservice.enums.ChargeType;
import com.jackie.accountingservice.service.ChargeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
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
@RequestMapping("/api/charges")
@RequiredArgsConstructor
public class ChargeController {

    private final ChargeService chargeService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ChargeResponseDto> createCharge(
            @Valid @RequestBody ChargeRequestDto request,
            Authentication authentication) {
        ChargeResponseDto created = chargeService.create(request, authentication.getName());
        URI location = URI.create("/api/charges/" + created.getId());
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public ResponseEntity<List<ChargeResponseDto>> getCharges(
            @RequestParam(required = false) Long propertyId,
            @RequestParam(required = false) ChargeType chargeType,
            @RequestParam(required = false) AccountingStatus status) {
        return ResponseEntity.ok(chargeService.getAll(propertyId, chargeType, status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChargeResponseDto> getCharge(@PathVariable Long id) {
        return ResponseEntity.ok(chargeService.getById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ChargeResponseDto> updateCharge(
            @PathVariable Long id,
            @Valid @RequestBody ChargeRequestDto request) {
        return ResponseEntity.ok(chargeService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteCharge(@PathVariable Long id) {
        chargeService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
