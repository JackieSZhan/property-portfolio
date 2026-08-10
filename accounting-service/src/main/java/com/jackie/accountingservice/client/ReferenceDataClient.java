package com.jackie.accountingservice.client;

import com.jackie.accountingservice.exception.ExternalServiceException;
import com.jackie.accountingservice.exception.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.Objects;

@Component
public class ReferenceDataClient {

    private final RestClient propertyRestClient;
    private final RestClient tenancyRestClient;
    private final RestClient workOrderRestClient;

    public ReferenceDataClient(
            @Qualifier("propertyRestClient") RestClient propertyRestClient,
            @Qualifier("tenancyRestClient") RestClient tenancyRestClient,
            @Qualifier("workOrderRestClient") RestClient workOrderRestClient) {
        this.propertyRestClient = propertyRestClient;
        this.tenancyRestClient = tenancyRestClient;
        this.workOrderRestClient = workOrderRestClient;
    }

    public void validateChargeTarget(Long propertyId, Long unitId, Long leaseId) {
        validatePropertyTarget(propertyId, unitId);

        if (leaseId == null) {
            return;
        }

        LeaseReference lease = get(
                tenancyRestClient,
                "/api/leases/{id}",
                leaseId,
                LeaseReference.class,
                "Lease"
        );

        if (!propertyId.equals(lease.propertyId())) {
            throw new IllegalArgumentException(
                    "Lease " + leaseId + " does not belong to property id: " + propertyId
            );
        }
        if (!Objects.equals(unitId, lease.unitId())) {
            throw new IllegalArgumentException(
                    "The charge unit does not match lease id: " + leaseId
            );
        }
    }

    public void validateVendorBillTarget(
            Long propertyId,
            Long unitId,
            Long workOrderId,
            Long vendorId) {
        validatePropertyTarget(propertyId, unitId);
        get(workOrderRestClient, "/api/vendors/{id}", vendorId, VendorReference.class, "Vendor");

        if (workOrderId == null) {
            return;
        }

        WorkOrderReference workOrder = get(
                workOrderRestClient,
                "/api/work-orders/{id}",
                workOrderId,
                WorkOrderReference.class,
                "Work order"
        );

        if (!propertyId.equals(workOrder.propertyId())) {
            throw new IllegalArgumentException(
                    "Work order " + workOrderId + " does not belong to property id: " + propertyId
            );
        }
        if (!Objects.equals(unitId, workOrder.unitId())) {
            throw new IllegalArgumentException(
                    "The vendor bill unit does not match work order id: " + workOrderId
            );
        }
        if (workOrder.vendor() != null && !vendorId.equals(workOrder.vendor().id())) {
            throw new IllegalArgumentException(
                    "The vendor bill vendor does not match work order id: " + workOrderId
            );
        }
    }

    private void validatePropertyTarget(Long propertyId, Long unitId) {
        get(propertyRestClient, "/api/properties/{id}", propertyId, PropertyReference.class, "Property");

        if (unitId == null) {
            return;
        }

        UnitReference unit = get(
                propertyRestClient,
                "/api/units/{id}",
                unitId,
                UnitReference.class,
                "Unit"
        );
        if (!propertyId.equals(unit.propertyId())) {
            throw new IllegalArgumentException(
                    "Unit " + unitId + " does not belong to property id: " + propertyId
            );
        }
    }

    private <T> T get(
            RestClient client,
            String path,
            Long id,
            Class<T> responseType,
            String resourceName) {
        try {
            T response = client.get()
                    .uri(path, id)
                    .retrieve()
                    .body(responseType);
            if (response == null) {
                throw new ExternalServiceException(
                        resourceName + " service returned an empty response", null);
            }
            return response;
        } catch (HttpClientErrorException.NotFound exception) {
            throw new ResourceNotFoundException(resourceName + " not found with id: " + id);
        } catch (RestClientException exception) {
            throw new ExternalServiceException(resourceName + " service is unavailable", exception);
        }
    }

    public record PropertyReference(Long id) {
    }

    public record UnitReference(Long id, Long propertyId) {
    }

    public record LeaseReference(Long id, Long propertyId, Long unitId) {
    }

    public record VendorReference(Long id) {
    }

    public record WorkOrderVendorReference(Long id) {
    }

    public record WorkOrderReference(
            Long id,
            Long propertyId,
            Long unitId,
            WorkOrderVendorReference vendor) {
    }
}
