package com.jackie.workorderservice.controller;

import com.jackie.workorderservice.dto.WorkOrderRequestDto;
import com.jackie.workorderservice.dto.WorkOrderResponseDto;
import com.jackie.workorderservice.dto.WorkOrderStatusRequestDto;
import com.jackie.workorderservice.enums.WorkOrderStatus;
import com.jackie.workorderservice.service.WorkOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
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
@RequestMapping("/api/work-orders")
@RequiredArgsConstructor
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<WorkOrderResponseDto> createWorkOrder(
            @Valid @RequestBody WorkOrderRequestDto request,
            Authentication authentication) {
        WorkOrderResponseDto created = workOrderService.create(request, authentication.getName());
        URI location = URI.create("/api/work-orders/" + created.getId());
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public ResponseEntity<List<WorkOrderResponseDto>> getWorkOrders(
            @RequestParam(required = false) WorkOrderStatus status,
            @RequestParam(required = false) Long propertyId,
            @RequestParam(required = false) Long vendorId) {
        return ResponseEntity.ok(workOrderService.getAll(status, propertyId, vendorId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<WorkOrderResponseDto> getWorkOrder(@PathVariable Long id) {
        return ResponseEntity.ok(workOrderService.getById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<WorkOrderResponseDto> updateWorkOrder(
            @PathVariable Long id,
            @Valid @RequestBody WorkOrderRequestDto request) {
        return ResponseEntity.ok(workOrderService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<WorkOrderResponseDto> updateWorkOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody WorkOrderStatusRequestDto request) {
        return ResponseEntity.ok(
                workOrderService.updateStatus(id, request.getStatus(), request.getVersion())
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteWorkOrder(@PathVariable Long id) {
        workOrderService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
