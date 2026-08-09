package com.jackie.tenancyservice.repository;

import com.jackie.tenancyservice.entity.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TenantRepository extends JpaRepository<Tenant, Long> {

    List<Tenant> findAllByOrderByFullNameAsc();

    List<Tenant> findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrderByFullNameAsc(
            String fullName, String email);
}
