package com.jackie.propertyportfolio.repository;

import com.jackie.propertyportfolio.entity.Property;
import com.jackie.propertyportfolio.enums.PropertyType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {

    List<Property> findByAddr1ContainingIgnoreCase(String address);

    List<Property> findByNameContainingIgnoreCase(String name);

    List<Property> findByType(PropertyType type);

    List<Property> findByActive(Boolean active);

}
