package com.jackie.workorderservice.service;

import com.jackie.workorderservice.dto.WorkOrderRequestDto;
import com.jackie.workorderservice.dto.WorkOrderResponseDto;
import com.jackie.workorderservice.enums.WorkOrderStatus;

import java.util.List;

public interface WorkOrderService {
    WorkOrderResponseDto create(WorkOrderRequestDto request, String createdByEmail);

    List<WorkOrderResponseDto> getAll(WorkOrderStatus status, Long propertyId, Long vendorId);

    WorkOrderResponseDto getById(Long id);

    WorkOrderResponseDto update(Long id, WorkOrderRequestDto request);

    WorkOrderResponseDto updateStatus(Long id, WorkOrderStatus status, Long expectedVersion);

    void delete(Long id);
}
