package com.jackie.accountingservice.service;

import com.jackie.accountingservice.aop.LogExecutionTime;
import com.jackie.accountingservice.dto.PaymentRequestDto;
import com.jackie.accountingservice.dto.PaymentResponseDto;
import com.jackie.accountingservice.entity.Charge;
import com.jackie.accountingservice.entity.Payment;
import com.jackie.accountingservice.entity.VendorBill;
import com.jackie.accountingservice.enums.AccountingStatus;
import com.jackie.accountingservice.enums.PaymentDirection;
import com.jackie.accountingservice.exception.ConflictException;
import com.jackie.accountingservice.exception.ResourceNotFoundException;
import com.jackie.accountingservice.repository.ChargeRepository;
import com.jackie.accountingservice.repository.PaymentRepository;
import com.jackie.accountingservice.repository.VendorBillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;
    private final ChargeRepository chargeRepository;
    private final VendorBillRepository vendorBillRepository;

    @Override
    @Transactional
    @LogExecutionTime
    public PaymentResponseDto create(PaymentRequestDto request, String createdByEmail) {
        validateTarget(request);

        Payment payment = new Payment();
        payment.setAmount(request.getAmount());
        payment.setPaymentDate(request.getPaymentDate());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setReferenceNumber(normalize(request.getReferenceNumber()));
        payment.setNote(normalize(request.getNote()));
        payment.setCreatedByEmail(createdByEmail);

        if (request.getChargeId() != null) {
            applyToCharge(request.getChargeId(), payment);
        } else {
            applyToVendorBill(request.getVendorBillId(), payment);
        }

        paymentRepository.saveAndFlush(payment);
        updateTargetStatus(payment);
        paymentRepository.flush();
        return toResponse(payment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponseDto> getAll(Long propertyId, PaymentDirection direction) {
        return paymentRepository.search(propertyId, direction).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PaymentResponseDto getById(Long id) {
        Payment payment = paymentRepository.findDetailedById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found with id: " + id));
        return toResponse(payment);
    }

    private void validateTarget(PaymentRequestDto request) {
        boolean hasCharge = request.getChargeId() != null;
        boolean hasVendorBill = request.getVendorBillId() != null;
        if (hasCharge == hasVendorBill) {
            throw new IllegalArgumentException(
                    "A payment must reference exactly one charge or vendor bill"
            );
        }
    }

    private void applyToCharge(Long chargeId, Payment payment) {
        Charge charge = chargeRepository.findByIdForUpdate(chargeId)
                .orElseThrow(() -> new ResourceNotFoundException("Charge not found with id: " + chargeId));
        ensurePayable(charge.getStatus(), "charge");
        BigDecimal alreadyPaid = paymentRepository.totalPaidForCharge(chargeId);
        ensureNoOverpayment(payment.getAmount(), charge.getAmount(), alreadyPaid, "charge");
        payment.setPropertyId(charge.getPropertyId());
        payment.setCharge(charge);
        payment.setDirection(PaymentDirection.INCOMING);
    }

    private void applyToVendorBill(Long vendorBillId, Payment payment) {
        VendorBill bill = vendorBillRepository.findByIdForUpdate(vendorBillId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Vendor bill not found with id: " + vendorBillId));
        ensurePayable(bill.getStatus(), "vendor bill");
        BigDecimal alreadyPaid = paymentRepository.totalPaidForVendorBill(vendorBillId);
        ensureNoOverpayment(payment.getAmount(), bill.getAmount(), alreadyPaid, "vendor bill");
        payment.setPropertyId(bill.getPropertyId());
        payment.setVendorBill(bill);
        payment.setDirection(PaymentDirection.OUTGOING);
    }

    private void ensurePayable(AccountingStatus status, String targetName) {
        if (status == AccountingStatus.VOID) {
            throw new ConflictException("A void " + targetName + " cannot receive a payment");
        }
        if (status == AccountingStatus.PAID) {
            throw new ConflictException("The " + targetName + " is already paid");
        }
    }

    private void ensureNoOverpayment(
            BigDecimal paymentAmount,
            BigDecimal originalAmount,
            BigDecimal alreadyPaid,
            String targetName) {
        BigDecimal remaining = originalAmount.subtract(alreadyPaid);
        if (paymentAmount.compareTo(remaining) > 0) {
            throw new ConflictException(
                    "Payment exceeds the remaining amount for this " + targetName
            );
        }
    }

    private void updateTargetStatus(Payment payment) {
        if (payment.getCharge() != null) {
            Charge charge = payment.getCharge();
            BigDecimal total = paymentRepository.totalPaidForCharge(charge.getId());
            charge.setStatus(statusFor(total, charge.getAmount()));
            return;
        }

        VendorBill bill = payment.getVendorBill();
        BigDecimal total = paymentRepository.totalPaidForVendorBill(bill.getId());
        bill.setStatus(statusFor(total, bill.getAmount()));
    }

    private AccountingStatus statusFor(BigDecimal totalPaid, BigDecimal amount) {
        return totalPaid.compareTo(amount) == 0
                ? AccountingStatus.PAID
                : AccountingStatus.PARTIALLY_PAID;
    }

    private PaymentResponseDto toResponse(Payment payment) {
        return PaymentResponseDto.builder()
                .id(payment.getId())
                .propertyId(payment.getPropertyId())
                .chargeId(payment.getCharge() == null ? null : payment.getCharge().getId())
                .vendorBillId(payment.getVendorBill() == null ? null : payment.getVendorBill().getId())
                .direction(payment.getDirection())
                .amount(payment.getAmount())
                .paymentDate(payment.getPaymentDate())
                .paymentMethod(payment.getPaymentMethod())
                .referenceNumber(payment.getReferenceNumber())
                .note(payment.getNote())
                .createdByEmail(payment.getCreatedByEmail())
                .createdAt(payment.getCreatedAt())
                .build();
    }

    private String normalize(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
