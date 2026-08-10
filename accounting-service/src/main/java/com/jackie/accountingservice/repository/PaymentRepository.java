package com.jackie.accountingservice.repository;

import com.jackie.accountingservice.entity.Payment;
import com.jackie.accountingservice.enums.PaymentDirection;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @EntityGraph(attributePaths = {"charge", "vendorBill"})
    @Query("""
            SELECT payment
            FROM Payment payment
            WHERE (:propertyId IS NULL OR payment.propertyId = :propertyId)
              AND (:direction IS NULL OR payment.direction = :direction)
            ORDER BY payment.paymentDate DESC, payment.id DESC
            """)
    List<Payment> search(
            @Param("propertyId") Long propertyId,
            @Param("direction") PaymentDirection direction
    );

    @EntityGraph(attributePaths = {"charge", "vendorBill"})
    @Query("SELECT payment FROM Payment payment WHERE payment.id = :id")
    Optional<Payment> findDetailedById(@Param("id") Long id);

    @Query("SELECT COALESCE(SUM(payment.amount), 0) FROM Payment payment WHERE payment.charge.id = :chargeId")
    BigDecimal totalPaidForCharge(@Param("chargeId") Long chargeId);

    @Query("SELECT COALESCE(SUM(payment.amount), 0) FROM Payment payment WHERE payment.vendorBill.id = :vendorBillId")
    BigDecimal totalPaidForVendorBill(@Param("vendorBillId") Long vendorBillId);

    @Query("""
            SELECT payment.charge.id AS targetId, SUM(payment.amount) AS total
            FROM Payment payment
            WHERE payment.charge.id IN :chargeIds
            GROUP BY payment.charge.id
            """)
    List<TargetPaymentTotal> totalsForCharges(@Param("chargeIds") Collection<Long> chargeIds);

    @Query("""
            SELECT payment.vendorBill.id AS targetId, SUM(payment.amount) AS total
            FROM Payment payment
            WHERE payment.vendorBill.id IN :vendorBillIds
            GROUP BY payment.vendorBill.id
            """)
    List<TargetPaymentTotal> totalsForVendorBills(
            @Param("vendorBillIds") Collection<Long> vendorBillIds);

    boolean existsByChargeId(Long chargeId);

    boolean existsByVendorBillId(Long vendorBillId);

    interface TargetPaymentTotal {
        Long getTargetId();

        BigDecimal getTotal();
    }

    static Map<Long, BigDecimal> toMap(List<TargetPaymentTotal> totals) {
        return totals.stream().collect(Collectors.toMap(
                TargetPaymentTotal::getTargetId,
                TargetPaymentTotal::getTotal
        ));
    }
}
