package com.rentflow.service;

import com.rentflow.config.JwtUtil;
import com.rentflow.dto.AuthDTOs.*;
import com.rentflow.model.Tenant;
import com.rentflow.model.User;
import com.rentflow.repository.TenantRepository;
import com.rentflow.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final UserRepository userRepository;
	private final TenantRepository tenantRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtUtil jwtUtil;

	@Transactional
	public AuthResponse register(RegisterRequest req) {
		if (userRepository.existsByEmail(req.getEmail())) {
			throw new RuntimeException("Email already registered");
		}

		// Create tenant org
		String tenantCode = "TC-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
		Tenant tenant = Tenant.builder().tenantCode(tenantCode).companyName(req.getCompanyName()).email(req.getEmail())
				.phone(req.getPhone()).plan("FREE").active(true).build();
		tenantRepository.save(tenant);

		// Create admin user for the tenant
		User user = User.builder().name(req.getName()).email(req.getEmail())
				.password(passwordEncoder.encode(req.getPassword())).role(User.Role.ADMIN).tenantCode(tenantCode)
				.active(true).build();
		userRepository.save(user);

		String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name(), tenantCode);

		return AuthResponse.builder().token(token).email(user.getEmail()).name(user.getName())
				.role(user.getRole().name()).tenantCode(tenantCode).message("Registration successful").build();
	}

	public AuthResponse login(LoginRequest req) {
		User user = userRepository.findByEmail(req.getEmail())
				.orElseThrow(() -> new RuntimeException("Invalid credentials"));

		if (!passwordEncoder.matches(req.getPassword(), user.getPassword())) {
			throw new RuntimeException("Invalid credentials");
		}

		if (!user.getActive()) {
			throw new RuntimeException("Account is deactivated");
		}

		String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name(), user.getTenantCode());

		return AuthResponse.builder().token(token).email(user.getEmail()).name(user.getName())
				.role(user.getRole().name()).tenantCode(user.getTenantCode()).message("Login successful").build();
	}
}