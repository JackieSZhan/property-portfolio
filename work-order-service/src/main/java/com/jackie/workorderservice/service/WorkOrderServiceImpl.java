package com.jackie.workorderservice.service;

import com.jackie.workorderservice.aop.LogExecutionTime;
import com.jackie.workorderservice.client.PropertyCatalogClient;
import com.jackie.workorderservice.dto.WorkOrderRequestDto;
import com.jackie.workorderservice.dto.WorkOrderResponseDto;
import com.jackie.workorderservice.dto.WorkOrderVendorResponseDto;
import com.jackie.workorderservice.entity.Vendor;
import com.jackie.workorderservice.entity.WorkOrder;
import com.jackie.workorderservice.enums.WorkOrderStatus;
import com.jackie.workorderservice.exception.ConflictException;
import com.jackie.workorderservice.exception.ResourceNotFoundException;
import com.jackie.workorderservice.repository.VendorRepository;
import com.jackie.workorderservice.repository.WorkOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WorkOrderServiceImpl implements WorkOrderService {

    private final WorkOrderRepository workOrderRepository;
    private final VendorRepository vendorRepository;
    private final PropertyCatalogClient propertyCatalogClient;

    @Override
    @Transactional
    @LogExecutionTime
    public WorkOrderResponseDto create(WorkOrderRequestDto request, String createdByEmail) {
        validate(request);

        WorkOrder workOrder = new WorkOrder();
        workOrder.setCreatedByEmail(createdByEmail);
        apply(request, workOrder, WorkOrderStatus.OPEN);
        return toResponse(workOrderRepository.save(workOrder));
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkOrderResponseDto> getAll(
            WorkOrderStatus status, Long propertyId, Long vendorId) {
        return workOrderRepository.search(status, propertyId, vendorId).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public WorkOrderResponseDto getById(Long id) {
        return toResponse(findDetailedOrThrow(id));
    }

    @Override
    @Transactional
    @LogExecutionTime
    public WorkOrderResponseDto update(Long id, WorkOrderRequestDto request) {
        validate(request);
        WorkOrder workOrder = findDetailedOrThrow(id);
        requireCurrentVersion(request.getVersion(), workOrder);
        apply(request, workOrder, workOrder.getStatus());
        workOrderRepository.flush();
        return toResponse(workOrder);
    }

    @Override
    @Transactional
    public WorkOrderResponseDto updateStatus(Long id, WorkOrderStatus status, Long expectedVersion) {
        WorkOrder workOrder = findDetailedOrThrow(id);
        requireCurrentVersion(expectedVersion, workOrder);
        workOrder.setStatus(status);
        workOrderRepository.flush();
        return toResponse(workOrder);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        WorkOrder workOrder = workOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Work order not found with id: " + id));
        workOrderRepository.delete(workOrder);
    }

    private void validate(WorkOrderRequestDto request) {
        propertyCatalogClient.validateTarget(request.getPropertyId(), request.getUnitId());

        if (request.getAmountDue() != null && !StringUtils.hasText(request.getInvoiceNumber())) {
            throw new IllegalArgumentException("Invoice number is required when an amount due is provided");
        }
    }

    private void apply(
            WorkOrderRequestDto request,
            WorkOrder workOrder,
            WorkOrderStatus defaultStatus) {
        workOrder.setPropertyId(request.getPropertyId());
        workOrder.setUnitId(request.getUnitId());
        workOrder.setVendor(resolveVendor(request.getVendorId()));
        workOrder.setTitle(request.getTitle().trim());
        workOrder.setDescription(request.getDescription().trim());
        workOrder.setStatus(request.getStatus() == null ? defaultStatus : request.getStatus());
        workOrder.setEstimate(request.getEstimate());
        workOrder.setInvoiceNumber(normalize(request.getInvoiceNumber()));
        workOrder.setAmountDue(request.getAmountDue());
        workOrder.setPaymentDueDate(request.getPaymentDueDate());
    }

    private Vendor resolveVendor(Long vendorId) {
        if (vendorId == null) {
            return null;
        }
        return vendorRepository.findById(vendorId)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found with id: " + vendorId));
    }

    private WorkOrder findDetailedOrThrow(Long id) {
        return workOrderRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Work order not found with id: " + id));
    }

    private void requireCurrentVersion(Long expectedVersion, WorkOrder workOrder) {
        if (expectedVersion == null) {
            throw new IllegalArgumentException("Version is required when updating a work order");
        }
        if (!expectedVersion.equals(workOrder.getVersion())) {
            throw new ConflictException(
                    "The work order was updated by another request. Reload it and try again."
            );
        }
    }

    private String normalize(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private WorkOrderResponseDto toResponse(WorkOrder workOrder) {
        return WorkOrderResponseDto.builder()
                .id(workOrder.getId())
                .propertyId(workOrder.getPropertyId())
                .unitId(workOrder.getUnitId())
                .vendor(toVendorResponse(workOrder.getVendor()))
                .title(workOrder.getTitle())
                .description(workOrder.getDescription())
                .status(workOrder.getStatus())
                .estimate(workOrder.getEstimate())
                .invoiceNumber(workOrder.getInvoiceNumber())
                .amountDue(workOrder.getAmountDue())
                .paymentDueDate(workOrder.getPaymentDueDate())
                .createdByEmail(workOrder.getCreatedByEmail())
                .version(workOrder.getVersion())
                .createdAt(workOrder.getCreatedAt())
                .updatedAt(workOrder.getUpdatedAt())
                .build();
    }

    private WorkOrderVendorResponseDto toVendorResponse(Vendor vendor) {
        if (vendor == null) {
            return null;
        }

        String displayName;
        if (vendor.getCompanyName() == null) {
            displayName = vendor.getFullName();
        } else if (vendor.getFullName() == null) {
            displayName = vendor.getCompanyName();
        } else {
            displayName = vendor.getCompanyName() + " - " + vendor.getFullName();
        }

        return WorkOrderVendorResponseDto.builder()
                .id(vendor.getId())
                .displayName(displayName)
                .build();
    }
}
