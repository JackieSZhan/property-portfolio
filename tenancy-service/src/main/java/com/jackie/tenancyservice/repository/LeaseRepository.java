package com.jackie.tenancyservice.repository;

import com.jackie.tenancyservice.entity.Lease;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LeaseRepository extends JpaRepository<Lease, Long> {

    @Override
    @EntityGraph(attributePaths = "tenants")
    Optional<Lease> findById(Long id);

    @EntityGraph(attributePaths = "tenants")
    List<Lease> findAllByOrderByStartDateDesc();

    @Query("""
            select lease
            from Lease lease
            join lease.tenants tenant
            where tenant.id = :tenantId
            order by lease.startDate desc
            """)
    List<Lease> findAllByTenantId(@Param("tenantId") Long tenantId);

    boolean existsByTenantsId(Long tenantId);

    @Query("""
            select (count(lease) > 0)
            from Lease lease
            where lease.propertyId = :propertyId
              and lease.startDate <= :endDate
              and coalesce(lease.terminatedOn, lease.endDate) >= :startDate
              and (:excludeId is null or lease.id <> :excludeId)
            """)
    boolean hasPropertyOverlap(
            @Param("propertyId") Long propertyId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("excludeId") Long excludeId);

    @Query("""
            select (count(lease) > 0)
            from Lease lease
            where lease.propertyId = :propertyId
              and (lease.unitId is null or lease.unitId = :unitId)
              and lease.startDate <= :endDate
              and coalesce(lease.terminatedOn, lease.endDate) >= :startDate
              and (:excludeId is null or lease.id <> :excludeId)
            """)
    boolean hasUnitOverlap(
            @Param("propertyId") Long propertyId,
            @Param("unitId") Long unitId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("excludeId") Long excludeId);
}
