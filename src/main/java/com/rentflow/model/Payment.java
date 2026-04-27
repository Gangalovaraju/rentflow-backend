package com.rentflow.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String tenantCode;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "lease_id")
	@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
	private Lease lease;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal amount;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal lateFee;

	private LocalDate dueDate;
	private LocalDate paidDate;

	@Enumerated(EnumType.STRING)
	private PaymentStatus status; // PENDING, PAID, OVERDUE, PARTIAL, WAIVED

	@Enumerated(EnumType.STRING)
	private PaymentMethod method; // CASH, BANK_TRANSFER, UPI, CHEQUE, ONLINE

	private String transactionId;
	private String receiptNumber;
	private String notes;

	@Column(updatable = false)
	private LocalDateTime createdAt;

	@PrePersist
	protected void onCreate() {
		createdAt = LocalDateTime.now();
		if (lateFee == null)
			lateFee = BigDecimal.ZERO;
		if (status == null)
			status = PaymentStatus.PENDING;
	}

	public enum PaymentStatus {
		PENDING, PAID, OVERDUE, PARTIAL, WAIVED
	}

	public enum PaymentMethod {
		CASH, BANK_TRANSFER, UPI, CHEQUE, ONLINE
	}
}
