package com.jackie.accountingservice.service;

import com.jackie.accountingservice.aop.LogExecutionTime;
import com.jackie.accountingservice.client.ReferenceDataClient;
import com.jackie.accountingservice.dto.VendorBillRequestDto;
import com.jackie.accountingservice.dto.VendorBillResponseDto;
import com.jackie.accountingservice.entity.VendorBill;
import com.jackie.accountingservice.enums.AccountingStatus;
import com.jackie.accountingservice.enums.ExpenseCategory;
import com.jackie.accountingservice.exception.ConflictException;
import com.jackie.accountingservice.exception.ResourceNotFoundException;
import com.jackie.accountingservice.repository.PaymentRepository;
import com.jackie.accountingservice.repository.VendorBillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class VendorBillServiceImpl implements VendorBillService {

    private final VendorBillRepository vendorBillRepository;
    private final PaymentRepository paymentRepository;
    private final ReferenceDataClient referenceDataClient;
    private final Clock clock;

    @Override
    @Transactional
    @LogExecutionTime
    public VendorBillResponseDto create(VendorBillRequestDto request, String createdByEmail) {
        validate(request);
        VendorBill bill = new VendorBill();
        bill.setStatus(AccountingStatus.OPEN);
        bill.setCreatedByEmail(createdByEmail);
        apply(request, bill);
        return toResponse(vendorBillRepository.save(bill), BigDecimal.ZERO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VendorBillResponseDto> getAll(
            Long propertyId,
            Long vendorId,
            ExpenseCategory category,
            AccountingStatus status) {
        List<VendorBill> bills = vendorBillRepository.search(propertyId, vendorId, category, status);
        Map<Long, BigDecimal> totals = bills.isEmpty()
                ? Map.of()
                : PaymentRepository.toMap(paymentRepository.totalsForVendorBills(
                        bills.stream().map(VendorBill::getId).toList()));
        return bills.stream()
                .map(bill -> toResponse(bill, totals.getOrDefault(bill.getId(), BigDecimal.ZERO)))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VendorBillResponseDto getById(Long id) {
        VendorBill bill = findOrThrow(id);
        return toResponse(bill, paymentRepository.totalPaidForVendorBill(id));
    }

    @Override
    @Transactional
    @LogExecutionTime
    public VendorBillResponseDto update(Long id, VendorBillRequestDto request) {
        VendorBill bill = findOrThrow(id);
        requireCurrentVersion(request.getVersion(), bill.getVersion());
        if (paymentRepository.existsByVendorBillId(id)) {
            throw new ConflictException("A vendor bill with payments cannot be updated");
        }
        validate(request);
        apply(request, bill);
        vendorBillRepository.flush();
        return toResponse(bill, BigDecimal.ZERO);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        VendorBill bill = findOrThrow(id);
        if (paymentRepository.existsByVendorBillId(id)) {
            throw new ConflictException("A vendor bill with payments cannot be deleted");
        }
        vendorBillRepository.delete(bill);
    }

    private void validate(VendorBillRequestDto request) {
        if (request.getDueDate() != null && request.getDueDate().isBefore(request.getBillDate())) {
            throw new IllegalArgumentException("Due date cannot be before bill date");
        }
        referenceDataClient.validateVendorBillTarget(
                request.getPropertyId(),
                request.getUnitId(),
                request.getWorkOrderId(),
                request.getVendorId()
        );
    }

    private void apply(VendorBillRequestDto request, VendorBill bill) {
        bill.setPropertyId(request.getPropertyId());
        bill.setUnitId(request.getUnitId());
        bill.setWorkOrderId(request.getWorkOrderId());
        bill.setVendorId(request.getVendorId());
        bill.setInvoiceNumber(normalize(request.getInvoiceNumber()));
        bill.setDescription(request.getDescription().trim());
        bill.setAmount(request.getAmount());
        bill.setBillDate(request.getBillDate());
        bill.setDueDate(request.getDueDate());
        bill.setCategory(request.getCategory());
    }

    private VendorBill findOrThrow(Long id) {
        return vendorBillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor bill not found with id: " + id));
    }

    private void requireCurrentVersion(Long expectedVersion, Long currentVersion) {
        if (expectedVersion == null) {
            throw new IllegalArgumentException("Version is required when updating a vendor bill");
        }
        if (!expectedVersion.equals(currentVersion)) {
            throw new ConflictException(
                    "The vendor bill was updated by another request. Reload it and try again."
            );
        }
    }

    private VendorBillResponseDto toResponse(VendorBill bill, BigDecimal amountPaid) {
        BigDecimal amountDue = bill.getAmount().subtract(amountPaid).max(BigDecimal.ZERO);
        boolean overdue = bill.getDueDate() != null
                && amountDue.signum() > 0
                && bill.getStatus() != AccountingStatus.VOID
                && bill.getDueDate().isBefore(LocalDate.now(clock));
        return VendorBillResponseDto.builder()
                .id(bill.getId())
                .propertyId(bill.getPropertyId())
                .unitId(bill.getUnitId())
                .workOrderId(bill.getWorkOrderId())
                .vendorId(bill.getVendorId())
                .invoiceNumber(bill.getInvoiceNumber())
                .description(bill.getDescription())
                .amount(bill.getAmount())
                .amountPaid(amountPaid)
                .amountDue(amountDue)
                .billDate(bill.getBillDate())
                .dueDate(bill.getDueDate())
                .category(bill.getCategory())
                .status(bill.getStatus())
                .overdue(overdue)
                .createdByEmail(bill.getCreatedByEmail())
                .version(bill.getVersion())
                .createdAt(bill.getCreatedAt())
                .updatedAt(bill.getUpdatedAt())
                .build();
    }

    private String normalize(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
