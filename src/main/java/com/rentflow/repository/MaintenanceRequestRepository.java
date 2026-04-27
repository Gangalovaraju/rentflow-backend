package com.rentflow.repository;

import com.rentflow.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaintenanceRequestRepository extends JpaRepository<MaintenanceRequest, Long> {

	List<MaintenanceRequest> findByTenantCode(String tenantCode);

	List<MaintenanceRequest> findByTenantCodeAndStatus(String tenantCode, MaintenanceRequest.RequestStatus status);

	@Query("SELECT COUNT(m) FROM MaintenanceRequest m WHERE m.tenantCode = :tc AND m.status = 'OPEN'")
	Long countOpenByTenantCode(@Param("tc") String tenantCode);
}