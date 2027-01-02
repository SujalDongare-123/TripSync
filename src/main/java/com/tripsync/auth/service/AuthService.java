package com.tripsync.auth.service;

import com.tripsync.auth.dto.AuthResponse;
import com.tripsync.auth.dto.LoginRequest;
import com.tripsync.auth.security.JwtService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {
	private final AuthenticationManager authenticationManager;

	private final JwtService jwtService;

	public AuthResponse login(LoginRequest request) {
		// 1. Normalize email
		String email = request.email().strip().toLowerCase(Locale.ROOT);

		// 2. Get password
		String password = request.password();

		// 3. Validate BCrypt password byte limit
		if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
			throw new BadCredentialsException("Invalid email or password");
		}

		// 4. Create unauthenticated token
		UsernamePasswordAuthenticationToken credentials = UsernamePasswordAuthenticationToken.unauthenticated(email,
				password);

		// 5. Authenticate user
		Authentication authentication = authenticationManager.authenticate(credentials);

		// 6. Generate JWT token
		String token = jwtService.generateToken(authentication.getName());

		// 7. Return login response
		return new AuthResponse(token, "Bearer", jwtService.getExpirationSeconds());
	}
}