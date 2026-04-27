package com.rentflow.repository;

import com.rentflow.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

	List<Payment> findByTenantCode(String tenantCode);

	List<Payment> findByTenantCodeAndStatus(String tenantCode, Payment.PaymentStatus status);

	@Query("SELECT SUM(p.amount) FROM Payment p WHERE p.tenantCode = :tc AND p.status = 'PAID'")
	java.math.BigDecimal sumCollectedByTenantCode(@Param("tc") String tenantCode);

	@Query("SELECT p FROM Payment p WHERE p.tenantCode = :tc AND p.dueDate < :today AND p.status = 'PENDING'")
	List<Payment> findOverdueByTenantCode(@Param("tc") String tenantCode, @Param("today") LocalDate today);

	@Query("SELECT p FROM Payment p WHERE p.lease.id = :leaseId ORDER BY p.dueDate DESC")
	List<Payment> findByLeaseId(@Param("leaseId") Long leaseId);
}