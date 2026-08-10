package com.jackie.accountingservice.repository;

import com.jackie.accountingservice.entity.VendorBill;
import com.jackie.accountingservice.enums.AccountingStatus;
import com.jackie.accountingservice.enums.ExpenseCategory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface VendorBillRepository extends JpaRepository<VendorBill, Long> {

    @Query("""
            SELECT bill
            FROM VendorBill bill
            WHERE (:propertyId IS NULL OR bill.propertyId = :propertyId)
              AND (:vendorId IS NULL OR bill.vendorId = :vendorId)
              AND (:category IS NULL OR bill.category = :category)
              AND (:status IS NULL OR bill.status = :status)
            ORDER BY bill.billDate DESC, bill.id DESC
            """)
    List<VendorBill> search(
            @Param("propertyId") Long propertyId,
            @Param("vendorId") Long vendorId,
            @Param("category") ExpenseCategory category,
            @Param("status") AccountingStatus status
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT bill FROM VendorBill bill WHERE bill.id = :id")
    Optional<VendorBill> findByIdForUpdate(@Param("id") Long id);
}
