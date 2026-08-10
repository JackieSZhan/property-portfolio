package com.jackie.accountingservice.service;

import com.jackie.accountingservice.dto.PaymentRequestDto;
import com.jackie.accountingservice.dto.PaymentResponseDto;
import com.jackie.accountingservice.enums.PaymentDirection;

import java.util.List;

public interface PaymentService {
    PaymentResponseDto create(PaymentRequestDto request, String createdByEmail);

    List<PaymentResponseDto> getAll(Long propertyId, PaymentDirection direction);

    PaymentResponseDto getById(Long id);
}
