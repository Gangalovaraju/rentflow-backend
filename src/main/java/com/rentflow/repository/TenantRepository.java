package com.rentflow.repository;

import com.rentflow.model.Tenant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TenantRepository extends JpaRepository<Tenant, Long> {

	Optional<Tenant> findByTenantCode(String tenantCode);

	Optional<Tenant> findByEmail(String email);

	boolean existsByTenantCode(String tenantCode);
}