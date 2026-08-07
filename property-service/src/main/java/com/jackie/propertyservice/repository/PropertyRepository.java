package com.jackie.propertyservice.repository;

import com.jackie.propertyservice.entity.Property;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface PropertyRepository extends JpaRepository<Property, Long> {

    boolean existsByAddressIgnoreCaseAndCityIgnoreCaseAndStateIgnoreCaseAndZipCode(
            String address,
            String city,
            String state,
            String zipCode
    );

    boolean existsByAddressIgnoreCaseAndCityIgnoreCaseAndStateIgnoreCaseAndZipCodeAndIdNot(
            String address,
            String city,
            String state,
            String zipCode,
            Long id
    );

    @Query("""
            SELECT p FROM Property p
            WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(p.address) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(p.city) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(p.state) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(p.zipCode) LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    List<Property> searchByKeyword(@Param("keyword") String keyword);
}
