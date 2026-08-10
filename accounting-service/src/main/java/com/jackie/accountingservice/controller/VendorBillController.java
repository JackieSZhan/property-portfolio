package com.jackie.accountingservice.controller;

import com.jackie.accountingservice.dto.VendorBillRequestDto;
import com.jackie.accountingservice.dto.VendorBillResponseDto;
import com.jackie.accountingservice.enums.AccountingStatus;
import com.jackie.accountingservice.enums.ExpenseCategory;
import com.jackie.accountingservice.service.VendorBillService;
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
@RequestMapping("/api/vendor-bills")
@RequiredArgsConstructor
public class VendorBillController {

    private final VendorBillService vendorBillService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VendorBillResponseDto> createVendorBill(
            @Valid @RequestBody VendorBillRequestDto request,
            Authentication authentication) {
        VendorBillResponseDto created = vendorBillService.create(request, authentication.getName());
        URI location = URI.create("/api/vendor-bills/" + created.getId());
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public ResponseEntity<List<VendorBillResponseDto>> getVendorBills(
            @RequestParam(required = false) Long propertyId,
            @RequestParam(required = false) Long vendorId,
            @RequestParam(required = false) ExpenseCategory category,
            @RequestParam(required = false) AccountingStatus status) {
        return ResponseEntity.ok(
                vendorBillService.getAll(propertyId, vendorId, category, status));
    }

    @GetMapping("/{id}")
    public ResponseEntity<VendorBillResponseDto> getVendorBill(@PathVariable Long id) {
        return ResponseEntity.ok(vendorBillService.getById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<VendorBillResponseDto> updateVendorBill(
            @PathVariable Long id,
            @Valid @RequestBody VendorBillRequestDto request) {
        return ResponseEntity.ok(vendorBillService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteVendorBill(@PathVariable Long id) {
        vendorBillService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
