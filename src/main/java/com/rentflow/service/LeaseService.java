package com.rentflow.service;

import com.rentflow.model.Lease;
import com.rentflow.model.Property;
import com.rentflow.repository.LeaseRepository;
import com.rentflow.repository.PropertyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaseService {

    private final LeaseRepository leaseRepository;
    private final PropertyRepository propertyRepository;

    public List<Lease> getAll(String tenantCode) {
        return leaseRepository.findByTenantCode(tenantCode);
    }

    public List<Lease> getExpiringLeases(String tenantCode) {
        // Leases expiring in the next 30 days
        return leaseRepository.findByTenantCodeAndLeaseEndBefore(
                tenantCode, LocalDate.now().plusDays(30));
    }

    @Transactional
    public Lease create(Long propertyId, Lease lease, String tenantCode) {
        Property property = propertyRepository.findById(propertyId)
                .filter(p -> p.getTenantCode().equals(tenantCode))
                .orElseThrow(() -> new RuntimeException("Property not found"));
        lease.setProperty(property);
        lease.setTenantCode(tenantCode);
        // Decrease available units
        if (property.getAvailableUnits() > 0) {
            property.setAvailableUnits(property.getAvailableUnits() - 1);
            propertyRepository.save(property);
        }
        return leaseRepository.save(lease);
    }

    @Transactional
    public Lease updateStatus(Long id, Lease.LeaseStatus status, String tenantCode) {
        Lease lease = leaseRepository.findById(id)
                .filter(l -> l.getTenantCode().equals(tenantCode))
                .orElseThrow(() -> new RuntimeException("Lease not found"));
        lease.setStatus(status);
        // If terminated, free up the unit
        if (status == Lease.LeaseStatus.TERMINATED || status == Lease.LeaseStatus.EXPIRED) {
            Property p = lease.getProperty();
            p.setAvailableUnits(p.getAvailableUnits() + 1);
            propertyRepository.save(p);
        }
        return leaseRepository.save(lease);
    }

    public Long countActive(String tenantCode) {
        return leaseRepository.countActiveByTenantCode(tenantCode);
    }
}