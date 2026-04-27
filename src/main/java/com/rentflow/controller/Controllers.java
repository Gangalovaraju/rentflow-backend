package com.rentflow.controller;

import com.rentflow.dto.AuthDTOs.*;
import com.rentflow.model.*;
import com.rentflow.service.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// ==================== AUTH ====================
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest req) {
        return ResponseEntity.ok(authService.register(req));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }
}

// ==================== DASHBOARD ====================
@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
class DashboardController {
    private final PropertyService propertyService;
    private final LeaseService leaseService;
    private final PaymentService paymentService;
    private final MaintenanceService maintenanceService;

    @GetMapping("/stats")
    public ResponseEntity<DashboardStats> getStats(HttpServletRequest request) {
        String tenantCode = (String) request.getAttribute("tenantCode");

        DashboardStats stats = DashboardStats.builder()
                .totalProperties(propertyService.countProperties(tenantCode))
                .activeLeases(leaseService.countActive(tenantCode))
                .openMaintenanceRequests(maintenanceService.countOpen(tenantCode))
                .overduePayments(paymentService.countOverdue(tenantCode))
                .totalCollected(paymentService.totalCollected(tenantCode))
                .availableUnits(propertyService.availableUnits(tenantCode))
                .build();

        return ResponseEntity.ok(stats);
    }
}

// ==================== PROPERTIES ====================
@RestController
@RequestMapping("/api/properties")
@RequiredArgsConstructor
class PropertyController {
    private final PropertyService propertyService;

    @GetMapping
    public ResponseEntity<List<Property>> getAll(HttpServletRequest request) {
        return ResponseEntity.ok(propertyService.getAllProperties(getTenant(request)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Property> getOne(@PathVariable Long id, HttpServletRequest request) {
        return ResponseEntity.ok(propertyService.getById(id, getTenant(request)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Property> create(@RequestBody Property property, HttpServletRequest request) {
        return ResponseEntity.ok(propertyService.create(property, getTenant(request)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Property> update(@PathVariable Long id, @RequestBody Property property, HttpServletRequest request) {
        return ResponseEntity.ok(propertyService.update(id, property, getTenant(request)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id, HttpServletRequest request) {
        propertyService.delete(id, getTenant(request));
        return ResponseEntity.ok(Map.of("message", "Property deleted"));
    }

    private String getTenant(HttpServletRequest req) {
        return (String) req.getAttribute("tenantCode");
    }
}

// ==================== LEASES ====================
@RestController
@RequestMapping("/api/leases")
@RequiredArgsConstructor
class LeaseController {
    private final LeaseService leaseService;

    @GetMapping
    public ResponseEntity<List<Lease>> getAll(HttpServletRequest request) {
        return ResponseEntity.ok(leaseService.getAll(getTenant(request)));
    }

    @GetMapping("/expiring")
    public ResponseEntity<List<Lease>> getExpiring(HttpServletRequest request) {
        return ResponseEntity.ok(leaseService.getExpiringLeases(getTenant(request)));
    }

    @PostMapping("/property/{propertyId}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Lease> create(@PathVariable Long propertyId, @RequestBody Lease lease, HttpServletRequest request) {
        return ResponseEntity.ok(leaseService.create(propertyId, lease, getTenant(request)));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Lease> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body, HttpServletRequest request) {
        return ResponseEntity.ok(leaseService.updateStatus(id, Lease.LeaseStatus.valueOf(body.get("status")), getTenant(request)));
    }

    private String getTenant(HttpServletRequest req) {
        return (String) req.getAttribute("tenantCode");
    }
}

// ==================== PAYMENTS ====================
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
class PaymentController {
    private final PaymentService paymentService;

    @GetMapping
    public ResponseEntity<List<Payment>> getAll(HttpServletRequest request) {
        return ResponseEntity.ok(paymentService.getAll(getTenant(request)));
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<Payment>> getOverdue(HttpServletRequest request) {
        return ResponseEntity.ok(paymentService.getOverdue(getTenant(request)));
    }

    @GetMapping("/lease/{leaseId}")
    public ResponseEntity<List<Payment>> getByLease(@PathVariable Long leaseId) {
        return ResponseEntity.ok(paymentService.getByLease(leaseId));
    }

    @PostMapping("/lease/{leaseId}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<Payment> record(@PathVariable Long leaseId, @RequestBody Payment payment, HttpServletRequest request) {
        return ResponseEntity.ok(paymentService.recordPayment(leaseId, payment, getTenant(request)));
    }

    @PostMapping("/generate-dues")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, String>> generateDues(HttpServletRequest request) {
        paymentService.generateMonthlyRentDues(getTenant(request));
        return ResponseEntity.ok(Map.of("message", "Monthly dues generated"));
    }

    private String getTenant(HttpServletRequest req) {
        return (String) req.getAttribute("tenantCode");
    }
}

// ==================== MAINTENANCE ====================
@RestController
@RequestMapping("/api/maintenance")
@RequiredArgsConstructor
class MaintenanceController {
    private final MaintenanceService maintenanceService;

    @GetMapping
    public ResponseEntity<List<MaintenanceRequest>> getAll(HttpServletRequest request) {
        return ResponseEntity.ok(maintenanceService.getAll(getTenant(request)));
    }

    @PostMapping
    public ResponseEntity<MaintenanceRequest> create(@RequestBody MaintenanceRequest req, HttpServletRequest request) {
        return ResponseEntity.ok(maintenanceService.create(req, getTenant(request)));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ResponseEntity<MaintenanceRequest> updateStatus(@PathVariable Long id, @RequestBody Map<String, String> body, HttpServletRequest request) {
        return ResponseEntity.ok(maintenanceService.updateStatus(id, MaintenanceRequest.RequestStatus.valueOf(body.get("status")), getTenant(request)));
    }

    private String getTenant(HttpServletRequest req) {
        return (String) req.getAttribute("tenantCode");
    }
}
