package com.jackie.accountingservice.repository;

import com.jackie.accountingservice.entity.Charge;
import com.jackie.accountingservice.enums.AccountingStatus;
import com.jackie.accountingservice.enums.ChargeCategory;
import com.jackie.accountingservice.enums.ChargeType;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ChargeRepository extends JpaRepository<Charge, Long> {

    @Query("""
            SELECT charge
            FROM Charge charge
            WHERE (:propertyId IS NULL OR charge.propertyId = :propertyId)
              AND (:chargeType IS NULL OR charge.chargeType = :chargeType)
              AND (:status IS NULL OR charge.status = :status)
            ORDER BY charge.dueDate DESC, charge.id DESC
            """)
    List<Charge> search(
            @Param("propertyId") Long propertyId,
            @Param("chargeType") ChargeType chargeType,
            @Param("status") AccountingStatus status
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT charge FROM Charge charge WHERE charge.id = :id")
    Optional<Charge> findByIdForUpdate(@Param("id") Long id);

    boolean existsByLeaseIdAndBillingPeriodAndCategory(
            Long leaseId, String billingPeriod, ChargeCategory category);

    boolean existsByLeaseIdAndBillingPeriodAndCategoryAndIdNot(
            Long leaseId, String billingPeriod, ChargeCategory category, Long id);
}
