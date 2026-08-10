package com.jackie.workorderservice.service;

import com.jackie.workorderservice.aop.LogExecutionTime;
import com.jackie.workorderservice.dto.VendorRequestDto;
import com.jackie.workorderservice.dto.VendorResponseDto;
import com.jackie.workorderservice.entity.Vendor;
import com.jackie.workorderservice.exception.ConflictException;
import com.jackie.workorderservice.exception.ResourceNotFoundException;
import com.jackie.workorderservice.repository.VendorRepository;
import com.jackie.workorderservice.repository.WorkOrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VendorServiceImpl implements VendorService {

    private final VendorRepository vendorRepository;
    private final WorkOrderRepository workOrderRepository;

    @Override
    @Transactional
    @LogExecutionTime
    public VendorResponseDto create(VendorRequestDto request) {
        Vendor vendor = new Vendor();
        apply(request, vendor);
        return toResponse(vendorRepository.save(vendor));
    }

    @Override
    @Transactional(readOnly = true)
    public List<VendorResponseDto> getAll() {
        return vendorRepository.findAllByOrderByCompanyNameAscFullNameAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public VendorResponseDto getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Override
    @Transactional
    @LogExecutionTime
    public VendorResponseDto update(Long id, VendorRequestDto request) {
        Vendor vendor = findOrThrow(id);
        apply(request, vendor);
        return toResponse(vendor);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Vendor vendor = findOrThrow(id);
        if (workOrderRepository.existsByVendorId(id)) {
            throw new ConflictException("Vendor cannot be deleted while assigned to work orders");
        }
        vendorRepository.delete(vendor);
    }

    private Vendor findOrThrow(Long id) {
        return vendorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found with id: " + id));
    }

    private void apply(VendorRequestDto request, Vendor vendor) {
        String fullName = normalize(request.getFullName());
        String companyName = normalize(request.getCompanyName());

        if (fullName == null && companyName == null) {
            throw new IllegalArgumentException("A vendor must have a full name or company name");
        }

        vendor.setFullName(fullName);
        vendor.setCompanyName(companyName);
    }

    private String normalize(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }

    private VendorResponseDto toResponse(Vendor vendor) {
        return VendorResponseDto.builder()
                .id(vendor.getId())
                .fullName(vendor.getFullName())
                .companyName(vendor.getCompanyName())
                .displayName(displayName(vendor))
                .createdAt(vendor.getCreatedAt())
                .updatedAt(vendor.getUpdatedAt())
                .build();
    }

    private String displayName(Vendor vendor) {
        if (vendor.getCompanyName() == null) {
            return vendor.getFullName();
        }
        if (vendor.getFullName() == null) {
            return vendor.getCompanyName();
        }
        return vendor.getCompanyName() + " - " + vendor.getFullName();
    }
}
