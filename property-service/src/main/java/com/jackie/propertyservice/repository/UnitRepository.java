package com.jackie.propertyservice.repository;

import com.jackie.propertyservice.entity.Unit;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UnitRepository extends JpaRepository<Unit, Long> {

    @Override
    @EntityGraph(attributePaths = "property")
    Optional<Unit> findById(Long id);

    @EntityGraph(attributePaths = "property")
    List<Unit> findByPropertyIdOrderByUnitAsc(Long propertyId);

    boolean existsByPropertyIdAndUnitIgnoreCase(Long propertyId, String unit);

    boolean existsByPropertyIdAndUnitIgnoreCaseAndIdNot(Long propertyId, String unit, Long id);
}
