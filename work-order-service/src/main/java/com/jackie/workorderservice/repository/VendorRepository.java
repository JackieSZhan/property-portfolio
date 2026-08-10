package com.jackie.workorderservice.repository;

import com.jackie.workorderservice.entity.Vendor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VendorRepository extends JpaRepository<Vendor, Long> {
    List<Vendor> findAllByOrderByCompanyNameAscFullNameAsc();
}
