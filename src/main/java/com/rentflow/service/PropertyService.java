package com.rentflow.service;

import com.rentflow.model.Property;
import com.rentflow.repository.PropertyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PropertyService {

    private final PropertyRepository propertyRepository;

    public List<Property> getAllProperties(String tenantCode) {
        return propertyRepository.findByTenantCode(tenantCode);
    }

    public Property getById(Long id, String tenantCode) {
        return propertyRepository.findById(id)
                .filter(p -> p.getTenantCode().equals(tenantCode))
                .orElseThrow(() -> new RuntimeException("Property not found"));
    }

    @Transactional
    public Property create(Property property, String tenantCode) {
        property.setTenantCode(tenantCode);
        if (property.getStatus() == null)
            property.setStatus(Property.PropertyStatus.ACTIVE);
        if (property.getAvailableUnits() == null)
            property.setAvailableUnits(property.getTotalUnits());
        return propertyRepository.save(property);
    }

    @Transactional
    public Property update(Long id, Property updated, String tenantCode) {
        Property existing = getById(id, tenantCode);
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        existing.setAddress(updated.getAddress());
        existing.setCity(updated.getCity());
        existing.setState(updated.getState());
        existing.setZipCode(updated.getZipCode());
        existing.setType(updated.getType());
        existing.setTotalUnits(updated.getTotalUnits());
        existing.setAvailableUnits(updated.getAvailableUnits());
        existing.setBaseRent(updated.getBaseRent());
        existing.setStatus(updated.getStatus());
        return propertyRepository.save(existing);
    }

    @Transactional
    public void delete(Long id, String tenantCode) {
        Property p = getById(id, tenantCode);
        propertyRepository.delete(p);
    }

    public Long countProperties(String tenantCode) {
        return propertyRepository.countByTenantCode(tenantCode);
    }

    public Integer availableUnits(String tenantCode) {
        Integer result = propertyRepository.sumAvailableUnitsByTenantCode(tenantCode);
        return result != null ? result : 0;
    }
}