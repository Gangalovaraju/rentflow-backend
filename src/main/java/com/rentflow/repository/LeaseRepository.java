package com.rentflow.repository;

import com.rentflow.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface LeaseRepository extends JpaRepository<Lease, Long> {

	@Query("SELECT l FROM Lease l JOIN FETCH l.property WHERE l.tenantCode = :tenantCode")
	List<Lease> findByTenantCode(@Param("tenantCode") String tenantCode);

	List<Lease> findByTenantCodeAndStatus(String tenantCode, Lease.LeaseStatus status);

	@Query("SELECT l FROM Lease l JOIN FETCH l.property WHERE l.tenantCode = :tenantCode AND l.leaseEnd < :date")
	List<Lease> findByTenantCodeAndLeaseEndBefore(@Param("tenantCode") String tenantCode,
			@Param("date") LocalDate date);

	@Query("SELECT COUNT(l) FROM Lease l WHERE l.tenantCode = :tc AND l.status = 'ACTIVE'")
	Long countActiveByTenantCode(@Param("tc") String tenantCode);

	Optional<Lease> findByRenterEmailAndTenantCode(String email, String tenantCode);
}