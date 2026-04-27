package com.rentflow.repository;

import com.rentflow.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {

	List<Property> findByTenantCode(String tenantCode);

	List<Property> findByTenantCodeAndStatus(String tenantCode, Property.PropertyStatus status);

	@Query("SELECT COUNT(p) FROM Property p WHERE p.tenantCode = :tc")
	Long countByTenantCode(@Param("tc") String tenantCode);

	@Query("SELECT SUM(p.availableUnits) FROM Property p WHERE p.tenantCode = :tc AND p.status = 'ACTIVE'")
	Integer sumAvailableUnitsByTenantCode(@Param("tc") String tenantCode);
}