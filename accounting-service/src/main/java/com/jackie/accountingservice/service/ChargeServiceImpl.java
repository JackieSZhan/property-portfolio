package com.jackie.accountingservice.service;

import com.jackie.accountingservice.aop.LogExecutionTime;
import com.jackie.accountingservice.client.ReferenceDataClient;
import com.jackie.accountingservice.dto.ChargeRequestDto;
import com.jackie.accountingservice.dto.ChargeResponseDto;
import com.jackie.accountingservice.entity.Charge;
import com.jackie.accountingservice.enums.AccountingStatus;
import com.jackie.accountingservice.enums.ChargeType;
import com.jackie.accountingservice.exception.ConflictException;
import com.jackie.accountingservice.exception.ResourceNotFoundException;
import com.jackie.accountingservice.repository.ChargeRepository;
import com.jackie.accountingservice.repository.PaymentRepository;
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
public class ChargeServiceImpl implements ChargeService {

    private final ChargeRepository chargeRepository;
    private final PaymentRepository paymentRepository;
    private final ReferenceDataClient referenceDataClient;
    private final Clock clock;

    @Override
    @Transactional
    @LogExecutionTime
    public ChargeResponseDto create(ChargeRequestDto request, String createdByEmail) {
        validate(request, null);
        Charge charge = new Charge();
        charge.setStatus(AccountingStatus.OPEN);
        charge.setCreatedByEmail(createdByEmail);
        apply(request, charge);
        return toResponse(chargeRepository.save(charge), BigDecimal.ZERO);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ChargeResponseDto> getAll(
            Long propertyId, ChargeType chargeType, AccountingStatus status) {
        List<Charge> charges = chargeRepository.search(propertyId, chargeType, status);
        Map<Long, BigDecimal> totals = charges.isEmpty()
                ? Map.of()
                : PaymentRepository.toMap(paymentRepository.totalsForCharges(
                        charges.stream().map(Charge::getId).toList()));
        return charges.stream()
                .map(charge -> toResponse(charge, totals.getOrDefault(charge.getId(), BigDecimal.ZERO)))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ChargeResponseDto getById(Long id) {
        Charge charge = findOrThrow(id);
        return toResponse(charge, paymentRepository.totalPaidForCharge(id));
    }

    @Override
    @Transactional
    @LogExecutionTime
    public ChargeResponseDto update(Long id, ChargeRequestDto request) {
        Charge charge = findOrThrow(id);
        requireCurrentVersion(request.getVersion(), charge.getVersion());
        if (paymentRepository.existsByChargeId(id)) {
            throw new ConflictException("A charge with payments cannot be updated");
        }
        validate(request, id);
        apply(request, charge);
        chargeRepository.flush();
        return toResponse(charge, BigDecimal.ZERO);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Charge charge = findOrThrow(id);
        if (paymentRepository.existsByChargeId(id)) {
            throw new ConflictException("A charge with payments cannot be deleted");
        }
        chargeRepository.delete(charge);
    }

    private void validate(ChargeRequestDto request, Long currentId) {
        if (request.getDueDate().isBefore(request.getChargeDate())) {
            throw new IllegalArgumentException("Due date cannot be before charge date");
        }

        String billingPeriod = normalize(request.getBillingPeriod());
        if (request.getChargeType() == ChargeType.RECURRING) {
            if (request.getLeaseId() == null) {
                throw new IllegalArgumentException("Lease id is required for a recurring charge");
            }
            if (billingPeriod == null) {
                throw new IllegalArgumentException("Billing period is required for a recurring charge");
            }
            boolean duplicate = currentId == null
                    ? chargeRepository.existsByLeaseIdAndBillingPeriodAndCategory(
                            request.getLeaseId(), billingPeriod, request.getCategory())
                    : chargeRepository.existsByLeaseIdAndBillingPeriodAndCategoryAndIdNot(
                            request.getLeaseId(), billingPeriod, request.getCategory(), currentId);
            if (duplicate) {
                throw new ConflictException(
                        "A recurring charge already exists for this lease, billing period, and category"
                );
            }
        } else if (billingPeriod != null) {
            throw new IllegalArgumentException("Billing period is only used for recurring charges");
        }

        referenceDataClient.validateChargeTarget(
                request.getPropertyId(), request.getUnitId(), request.getLeaseId());
    }

    private void apply(ChargeRequestDto request, Charge charge) {
        charge.setPropertyId(request.getPropertyId());
        charge.setUnitId(request.getUnitId());
        charge.setLeaseId(request.getLeaseId());
        charge.setChargeType(request.getChargeType());
        charge.setCategory(request.getCategory());
        charge.setDescription(request.getDescription().trim());
        charge.setAmount(request.getAmount());
        charge.setChargeDate(request.getChargeDate());
        charge.setDueDate(request.getDueDate());
        charge.setBillingPeriod(normalize(request.getBillingPeriod()));
    }

    private Charge findOrThrow(Long id) {
        return chargeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Charge not found with id: " + id));
    }

    private void requireCurrentVersion(Long expectedVersion, Long currentVersion) {
        if (expectedVersion == null) {
            throw new IllegalArgumentException("Version is required when updating a charge");
        }
        if (!expectedVersion.equals(currentVersion)) {
            throw new ConflictException("The charge was updated by another request. Reload it and try again.");
        }
    }

    private ChargeResponseDto toResponse(Charge charge, BigDecimal amountPaid) {
        BigDecimal amountDue = charge.getAmount().subtract(amountPaid).max(BigDecimal.ZERO);
        boolean overdue = amountDue.signum() > 0
                && charge.getStatus() != AccountingStatus.VOID
                && charge.getDueDate().isBefore(LocalDate.now(clock));
        return ChargeResponseDto.builder()
                .id(charge.getId())
                .propertyId(charge.getPropertyId())
                .unitId(charge.getUnitId())
                .leaseId(charge.getLeaseId())
                .chargeType(charge.getChargeType())
                .category(charge.getCategory())
                .description(charge.getDescription())
                .amount(charge.getAmount())
                .amountPaid(amountPaid)
                .amountDue(amountDue)
                .chargeDate(charge.getChargeDate())
                .dueDate(charge.getDueDate())
                .billingPeriod(charge.getBillingPeriod())
                .status(charge.getStatus())
                .overdue(overdue)
                .createdByEmail(charge.getCreatedByEmail())
                .version(charge.getVersion())
                .createdAt(charge.getCreatedAt())
                .updatedAt(charge.getUpdatedAt())
                .build();
    }

    private String normalize(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
