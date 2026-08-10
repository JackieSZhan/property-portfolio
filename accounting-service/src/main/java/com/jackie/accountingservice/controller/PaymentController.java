package com.jackie.accountingservice.controller;

import com.jackie.accountingservice.dto.PaymentRequestDto;
import com.jackie.accountingservice.dto.PaymentResponseDto;
import com.jackie.accountingservice.enums.PaymentDirection;
import com.jackie.accountingservice.service.PaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PaymentResponseDto> createPayment(
            @Valid @RequestBody PaymentRequestDto request,
            Authentication authentication) {
        PaymentResponseDto created = paymentService.create(request, authentication.getName());
        URI location = URI.create("/api/payments/" + created.getId());
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public ResponseEntity<List<PaymentResponseDto>> getPayments(
            @RequestParam(required = false) Long propertyId,
            @RequestParam(required = false) PaymentDirection direction) {
        return ResponseEntity.ok(paymentService.getAll(propertyId, direction));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponseDto> getPayment(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getById(id));
    }
}
