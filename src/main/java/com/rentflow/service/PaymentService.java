package com.rentflow.service;

import com.rentflow.model.Lease;
import com.rentflow.model.Payment;
import com.rentflow.repository.LeaseRepository;
import com.rentflow.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

	private final PaymentRepository paymentRepository;
	private final LeaseRepository leaseRepository;

	public List<Payment> getAll(String tenantCode) {
		return paymentRepository.findByTenantCode(tenantCode);
	}

	public List<Payment> getByLease(Long leaseId) {
		return paymentRepository.findByLeaseId(leaseId);
	}

	public List<Payment> getOverdue(String tenantCode) {
		return paymentRepository.findOverdueByTenantCode(tenantCode, LocalDate.now());
	}

	@Transactional
	public Payment recordPayment(Long leaseId, Payment payment, String tenantCode) {
		Lease lease = leaseRepository.findById(leaseId).filter(l -> l.getTenantCode().equals(tenantCode))
				.orElseThrow(() -> new RuntimeException("Lease not found"));
		payment.setLease(lease);
		payment.setTenantCode(tenantCode);
		if (payment.getPaidDate() == null)
			payment.setPaidDate(LocalDate.now());
		payment.setStatus(Payment.PaymentStatus.PAID);
		// Auto-generate receipt number
		payment.setReceiptNumber("RFP-" + System.currentTimeMillis());
		return paymentRepository.save(payment);
	}

	@Transactional
	public void generateMonthlyRentDues(String tenantCode) {
		List<Lease> activeLeases = leaseRepository.findByTenantCodeAndStatus(tenantCode, Lease.LeaseStatus.ACTIVE);
		LocalDate today = LocalDate.now();
		for (Lease lease : activeLeases) {
			LocalDate dueDate = today.withDayOfMonth(lease.getRentDueDay() != null ? lease.getRentDueDay() : 1);
			Payment payment = Payment.builder().lease(lease).tenantCode(tenantCode).amount(lease.getMonthlyRent())
					.lateFee(BigDecimal.ZERO).dueDate(dueDate).status(Payment.PaymentStatus.PENDING).build();
			paymentRepository.save(payment);
		}
	}

	public BigDecimal totalCollected(String tenantCode) {
		BigDecimal result = paymentRepository.sumCollectedByTenantCode(tenantCode);
		return result != null ? result : BigDecimal.ZERO;
	}

	public Long countOverdue(String tenantCode) {
		return (long) getOverdue(tenantCode).size();
	}
}