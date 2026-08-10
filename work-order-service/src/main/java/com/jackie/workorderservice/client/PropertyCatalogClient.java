package com.jackie.workorderservice.client;

import com.jackie.workorderservice.exception.ExternalServiceException;
import com.jackie.workorderservice.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
@RequiredArgsConstructor
public class PropertyCatalogClient {

    private final RestClient propertyRestClient;

    public void validateTarget(Long propertyId, Long unitId) {
        getProperty(propertyId);

        if (unitId == null) {
            return;
        }

        UnitReference unit = getUnit(unitId);
        if (!propertyId.equals(unit.propertyId())) {
            throw new IllegalArgumentException(
                    "Unit " + unitId + " does not belong to property id: " + propertyId
            );
        }
    }

    private PropertyReference getProperty(Long propertyId) {
        try {
            PropertyReference property = propertyRestClient.get()
                    .uri("/api/properties/{id}", propertyId)
                    .retrieve()
                    .body(PropertyReference.class);
            if (property == null) {
                throw new ExternalServiceException("Property service returned an empty response", null);
            }
            return property;
        } catch (HttpClientErrorException.NotFound exception) {
            throw new ResourceNotFoundException("Property not found with id: " + propertyId);
        } catch (RestClientException exception) {
            throw new ExternalServiceException("Property service is unavailable", exception);
        }
    }

    private UnitReference getUnit(Long unitId) {
        try {
            UnitReference unit = propertyRestClient.get()
                    .uri("/api/units/{id}", unitId)
                    .retrieve()
                    .body(UnitReference.class);
            if (unit == null) {
                throw new ExternalServiceException("Property service returned an empty response", null);
            }
            return unit;
        } catch (HttpClientErrorException.NotFound exception) {
            throw new ResourceNotFoundException("Unit not found with id: " + unitId);
        } catch (RestClientException exception) {
            throw new ExternalServiceException("Property service is unavailable", exception);
        }
    }

    public record PropertyReference(Long id) {
    }

    public record UnitReference(Long id, Long propertyId) {
    }
}
