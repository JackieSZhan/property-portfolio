package com.jackie.propertyportfolio.repository;

import com.jackie.propertyportfolio.entity.Property;
import com.jackie.propertyportfolio.enums.PropertyType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {

    List<Property> findByNameContainingIgnoreCase(String name);

    List<Property> findByType(PropertyType type);

    List<Property> findByActive(Boolean active);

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
    List<Property> searchByKeyword(
            @Param("keyword") String keyword
    );
}
