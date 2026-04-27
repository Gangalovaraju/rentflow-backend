package com.rentflow.service;

import com.rentflow.model.MaintenanceRequest;
import com.rentflow.repository.MaintenanceRequestRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MaintenanceService {

	private final MaintenanceRequestRepository maintenanceRequestRepository;

	public List<MaintenanceRequest> getAll(String tenantCode) {
		return maintenanceRequestRepository.findByTenantCode(tenantCode);
	}

	@Transactional
	public MaintenanceRequest create(MaintenanceRequest req, String tenantCode) {
		req.setTenantCode(tenantCode);
		return maintenanceRequestRepository.save(req);
	}

	@Transactional
	public MaintenanceRequest updateStatus(Long id, MaintenanceRequest.RequestStatus status, String tenantCode) {
		MaintenanceRequest req = maintenanceRequestRepository.findById(id)
				.filter(r -> r.getTenantCode().equals(tenantCode))
				.orElseThrow(() -> new RuntimeException("Maintenance request not found"));

		req.setStatus(status);
		if (status == MaintenanceRequest.RequestStatus.RESOLVED) {
			req.setResolvedAt(LocalDateTime.now());
		}

		return maintenanceRequestRepository.save(req);
	}

	public Long countOpen(String tenantCode) {
		return maintenanceRequestRepository.countOpenByTenantCode(tenantCode);
	}
}
