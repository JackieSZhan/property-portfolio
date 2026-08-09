package com.jackie.tenancyservice.service;

import com.jackie.tenancyservice.aop.LogExecutionTime;
import com.jackie.tenancyservice.dto.TenantRequestDto;
import com.jackie.tenancyservice.dto.TenantResponseDto;
import com.jackie.tenancyservice.entity.Lease;
import com.jackie.tenancyservice.entity.Tenant;
import com.jackie.tenancyservice.enums.TenantStatus;
import com.jackie.tenancyservice.exception.LeaseConflictException;
import com.jackie.tenancyservice.exception.ResourceNotFoundException;
import com.jackie.tenancyservice.repository.LeaseRepository;
import com.jackie.tenancyservice.repository.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class TenantServiceImpl implements TenantService {

    private final TenantRepository tenantRepository;
    private final LeaseRepository leaseRepository;
    private final Clock clock;

    @Override
    @Transactional
    @LogExecutionTime
    public TenantResponseDto create(TenantRequestDto request) {
        Tenant tenant = Tenant.builder()
                .fullName(request.getFullName().trim())
                .email(request.getEmail().trim().toLowerCase())
                .phone(request.getPhone().trim())
                .build();
        return toResponse(tenantRepository.save(tenant), TenantStatus.FUTURE);
    }

    @Override
    @Transactional(readOnly = true)
    @LogExecutionTime
    public List<TenantResponseDto> getAll(String query, TenantStatus status) {
        List<Tenant> tenants;
        if (query == null || query.isBlank()) {
            tenants = tenantRepository.findAllByOrderByFullNameAsc();
        } else {
            String normalizedQuery = query.trim();
            tenants = tenantRepository
                    .findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrderByFullNameAsc(
                            normalizedQuery, normalizedQuery);
        }
        Map<Long, List<Lease>> leasesByTenant = leasesByTenant();
        LocalDate today = LocalDate.now(clock);

        return tenants.stream()
                .map(tenant -> toResponse(
                        tenant,
                        resolveStatus(leasesByTenant.getOrDefault(tenant.getId(), List.of()), today)
                ))
                .filter(tenant -> status == null || tenant.getStatus() == status)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    @LogExecutionTime
    public TenantResponseDto getById(Long id) {
        Tenant tenant = findTenant(id);
        TenantStatus status = resolveStatus(
                leaseRepository.findAllByTenantId(id),
                LocalDate.now(clock)
        );
        return toResponse(tenant, status);
    }

    @Override
    @Transactional
    @LogExecutionTime
    public TenantResponseDto update(Long id, TenantRequestDto request) {
        Tenant tenant = findTenant(id);
        tenant.setFullName(request.getFullName().trim());
        tenant.setEmail(request.getEmail().trim().toLowerCase());
        tenant.setPhone(request.getPhone().trim());
        Tenant saved = tenantRepository.save(tenant);
        TenantStatus status = resolveStatus(
                leaseRepository.findAllByTenantId(id),
                LocalDate.now(clock)
        );
        return toResponse(saved, status);
    }

    @Override
    @Transactional
    @LogExecutionTime
    public void delete(Long id) {
        Tenant tenant = findTenant(id);
        if (leaseRepository.existsByTenantsId(id)) {
            throw new LeaseConflictException("A tenant with lease history cannot be deleted");
        }
        tenantRepository.delete(tenant);
    }

    private Tenant findTenant(Long id) {
        return tenantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tenant not found with id: " + id));
    }

    private Map<Long, List<Lease>> leasesByTenant() {
        Map<Long, List<Lease>> leasesByTenant = new HashMap<>();
        for (Lease lease : leaseRepository.findAllByOrderByStartDateDesc()) {
            for (Tenant tenant : lease.getTenants()) {
                leasesByTenant
                        .computeIfAbsent(tenant.getId(), ignored -> new ArrayList<>())
                        .add(lease);
            }
        }
        return leasesByTenant;
    }

    private TenantStatus resolveStatus(List<Lease> leases, LocalDate today) {
        boolean hasFutureLease = false;
        boolean hasPastLease = false;

        for (Lease lease : leases) {
            LocalDate effectiveEndDate = lease.getTerminatedOn() == null
                    ? lease.getEndDate()
                    : lease.getTerminatedOn();

            if (!today.isBefore(lease.getStartDate()) && !today.isAfter(effectiveEndDate)) {
                return TenantStatus.CURRENT;
            }
            if (today.isBefore(lease.getStartDate())) {
                hasFutureLease = true;
            } else {
                hasPastLease = true;
            }
        }

        if (hasFutureLease) {
            return TenantStatus.FUTURE;
        }
        if (hasPastLease) {
            return TenantStatus.PAST;
        }
        return TenantStatus.FUTURE;
    }

    private TenantResponseDto toResponse(Tenant tenant, TenantStatus status) {
        return TenantResponseDto.builder()
                .id(tenant.getId())
                .fullName(tenant.getFullName())
                .email(tenant.getEmail())
                .phone(tenant.getPhone())
                .status(status)
                .build();
    }
}
