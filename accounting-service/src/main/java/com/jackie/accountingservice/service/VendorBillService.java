package com.jackie.accountingservice.service;

import com.jackie.accountingservice.dto.VendorBillRequestDto;
import com.jackie.accountingservice.dto.VendorBillResponseDto;
import com.jackie.accountingservice.enums.AccountingStatus;
import com.jackie.accountingservice.enums.ExpenseCategory;

import java.util.List;

public interface VendorBillService {
    VendorBillResponseDto create(VendorBillRequestDto request, String createdByEmail);

    List<VendorBillResponseDto> getAll(
            Long propertyId, Long vendorId, ExpenseCategory category, AccountingStatus status);

    VendorBillResponseDto getById(Long id);

    VendorBillResponseDto update(Long id, VendorBillRequestDto request);

    void delete(Long id);
}
