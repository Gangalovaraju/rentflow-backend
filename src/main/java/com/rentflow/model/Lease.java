package com.rentflow.model;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Table(name = "leases")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lease {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String tenantCode;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "property_id", nullable = false)
	@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
	private Property property;

	@Column(nullable = false)
	private String unitNumber;

	// Tenant (renter) details
	@Column(nullable = false)
	private String renterName;

	@Column(nullable = false)
	private String renterEmail;

	private String renterPhone;

	@Column(nullable = false)
	private LocalDate leaseStart;

	@Column(nullable = false)
	private LocalDate leaseEnd;

	@Column(nullable = false, precision = 10, scale = 2)
	private BigDecimal monthlyRent;

	@Column(precision = 10, scale = 2)
	private BigDecimal securityDeposit;

	private Integer rentDueDay; // day of month rent is due (e.g. 1 = 1st of month)

	@Enumerated(EnumType.STRING)
	private LeaseStatus status; // ACTIVE, EXPIRED, TERMINATED, PENDING

	private String notes;

	@Column(updatable = false)
	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;

	@PrePersist
	protected void onCreate() {
		createdAt = LocalDateTime.now();
		updatedAt = LocalDateTime.now();
		if (status == null)
			status = LeaseStatus.PENDING;
	}

	@PreUpdate
	protected void onUpdate() {
		updatedAt = LocalDateTime.now();
	}

	public enum LeaseStatus {
		PENDING, ACTIVE, EXPIRED, TERMINATED
	}
}
