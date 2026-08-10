package com.jackie.workorderservice.repository;

import com.jackie.workorderservice.entity.WorkOrder;
import com.jackie.workorderservice.enums.WorkOrderStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long> {

    @EntityGraph(attributePaths = "vendor")
    @Query("""
            SELECT workOrder
            FROM WorkOrder workOrder
            LEFT JOIN workOrder.vendor vendor
            WHERE (:status IS NULL OR workOrder.status = :status)
              AND (:propertyId IS NULL OR workOrder.propertyId = :propertyId)
              AND (:vendorId IS NULL OR vendor.id = :vendorId)
            ORDER BY workOrder.createdAt DESC
            """)
    List<WorkOrder> search(
            @Param("status") WorkOrderStatus status,
            @Param("propertyId") Long propertyId,
            @Param("vendorId") Long vendorId
    );

    @EntityGraph(attributePaths = "vendor")
    @Query("SELECT workOrder FROM WorkOrder workOrder WHERE workOrder.id = :id")
    Optional<WorkOrder> findDetailedById(@Param("id") Long id);

    boolean existsByVendorId(Long vendorId);
}
