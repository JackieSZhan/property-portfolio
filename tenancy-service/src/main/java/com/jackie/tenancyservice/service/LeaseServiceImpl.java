package com.jackie.tenancyservice.service;

import com.jackie.tenancyservice.aop.LogExecutionTime;
import com.jackie.tenancyservice.client.PropertyCatalogClient;
import com.jackie.tenancyservice.dto.LeaseRequestDto;
import com.jackie.tenancyservice.dto.LeaseResponseDto;
import com.jackie.tenancyservice.dto.LeaseTenantResponseDto;
import com.jackie.tenancyservice.entity.Lease;
import com.jackie.tenancyservice.entity.Tenant;
import com.jackie.tenancyservice.exception.LeaseConflictException;
import com.jackie.tenancyservice.exception.ResourceNotFoundException;
import com.jackie.tenancyservice.repository.LeaseRepository;
import com.jackie.tenancyservice.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeaseServiceImpl implements LeaseService {

    private final LeaseRepository leaseRepository;
    private final TenantRepository tenantRepository;
    private final PropertyCatalogClient propertyCatalogClient;
    private final Clock clock;

    @Override
    @Transactional
    @LogExecutionTime
    public LeaseResponseDto create(LeaseRequestDto request) {
        validateRequest(request, null);
        Set<Tenant> tenants = findTenants(request.getTenantIds());

        Lease lease = Lease.builder()
                .propertyId(request.getPropertyId())
                .unitId(request.getUnitId())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .monthlyRent(request.getMonthlyRent())
                .tenants(tenants)
                .build();

        return toResponse(leaseRepository.save(lease));
    }

    @Override
    @Transactional(readOnly = true)
    @LogExecutionTime
    public List<LeaseResponseDto> getAll(Long propertyId) {
        return leaseRepository.findAllByOrderByStartDateDesc().stream()
                .filter(lease -> propertyId == null || propertyId.equals(lease.getPropertyId()))
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    @LogExecutionTime
    public LeaseResponseDto getById(Long id) {
        return toResponse(findLease(id));
    }

    @Override
    @Transactional
    @LogExecutionTime
    public LeaseResponseDto update(Long id, LeaseRequestDto request) {
        Lease lease = findLease(id);
        validateRequest(request, id);

        if (lease.getTerminatedOn() != null && lease.getTerminatedOn().isAfter(request.getEndDate())) {
            throw new IllegalArgumentException("End date cannot be before the lease termination date");
        }

        lease.setPropertyId(request.getPropertyId());
        lease.setUnitId(request.getUnitId());
        lease.setStartDate(request.getStartDate());
        lease.setEndDate(request.getEndDate());
        lease.setMonthlyRent(request.getMonthlyRent());
        lease.setTenants(findTenants(request.getTenantIds()));

        return toResponse(leaseRepository.save(lease));
    }

    @Override
    @Transactional
    @LogExecutionTime
    public LeaseResponseDto terminate(Long id, LocalDate terminatedOn) {
        Lease lease = findLease(id);
        if (terminatedOn.isBefore(lease.getStartDate()) || terminatedOn.isAfter(lease.getEndDate())) {
            throw new IllegalArgumentException("Termination date must be within the lease term");
        }
        lease.setTerminatedOn(terminatedOn);
        return toResponse(leaseRepository.save(lease));
    }

    @Override
    @Transactional
    @LogExecutionTime
    public void delete(Long id) {
        Lease lease = findLease(id);
        if (!LocalDate.now(clock).isBefore(lease.getStartDate())) {
            throw new LeaseConflictException("Only an upcoming lease can be deleted");
        }
        leaseRepository.delete(lease);
    }

    private void validateRequest(LeaseRequestDto request, Long excludeId) {
        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new IllegalArgumentException("End date must be on or after start date");
        }

        propertyCatalogClient.validateTarget(request.getPropertyId(), request.getUnitId());

        boolean overlaps = request.getUnitId() == null
                ? leaseRepository.hasPropertyOverlap(
                        request.getPropertyId(), request.getStartDate(), request.getEndDate(), excludeId)
                : leaseRepository.hasUnitOverlap(
                        request.getPropertyId(), request.getUnitId(),
                        request.getStartDate(), request.getEndDate(), excludeId);

        if (overlaps) {
            throw new LeaseConflictException("The property or unit already has an overlapping lease");
        }
    }

    private Set<Tenant> findTenants(Set<Long> tenantIds) {
        List<Tenant> tenants = tenantRepository.findAllById(tenantIds);
        Set<Long> foundIds = tenants.stream().map(Tenant::getId).collect(Collectors.toSet());
        Long missingId = tenantIds.stream()
                .filter(id -> !foundIds.contains(id))
                .findFirst()
                .orElse(null);

        if (missingId != null) {
            throw new ResourceNotFoundException("Tenant not found with id: " + missingId);
        }

        return tenants.stream()
                .sorted(Comparator.comparing(Tenant::getFullName, String.CASE_INSENSITIVE_ORDER))
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private Lease findLease(Long id) {
        return leaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Lease not found with id: " + id));
    }

    private LeaseResponseDto toResponse(Lease lease) {
        List<LeaseTenantResponseDto> tenants = lease.getTenants().stream()
                .map(this::toLeaseTenantResponse)
                .toList();

        return LeaseResponseDto.builder()
                .id(lease.getId())
                .propertyId(lease.getPropertyId())
                .unitId(lease.getUnitId())
                .tenants(tenants)
                .startDate(lease.getStartDate())
                .endDate(lease.getEndDate())
                .monthlyRent(lease.getMonthlyRent())
                .terminatedOn(lease.getTerminatedOn())
                .createdAt(lease.getCreatedAt())
                .updatedAt(lease.getUpdatedAt())
                .build();
    }

    private LeaseTenantResponseDto toLeaseTenantResponse(Tenant tenant) {
        return LeaseTenantResponseDto.builder()
                .id(tenant.getId())
                .fullName(tenant.getFullName())
                .email(tenant.getEmail())
                .phone(tenant.getPhone())
                .build();
    }
}
