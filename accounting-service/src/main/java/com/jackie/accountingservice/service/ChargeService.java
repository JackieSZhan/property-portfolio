package com.jackie.accountingservice.service;

import com.jackie.accountingservice.dto.ChargeRequestDto;
import com.jackie.accountingservice.dto.ChargeResponseDto;
import com.jackie.accountingservice.enums.AccountingStatus;
import com.jackie.accountingservice.enums.ChargeType;

import java.util.List;

public interface ChargeService {
    ChargeResponseDto create(ChargeRequestDto request, String createdByEmail);

    List<ChargeResponseDto> getAll(Long propertyId, ChargeType chargeType, AccountingStatus status);

    ChargeResponseDto getById(Long id);

    ChargeResponseDto update(Long id, ChargeRequestDto request);

    void delete(Long id);
}
