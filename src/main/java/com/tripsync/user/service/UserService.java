package com.tripsync.user.service;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.tripsync.user.dto.ChangePasswordRequest;
import com.tripsync.user.dto.RegisterRequest;
import com.tripsync.user.dto.UserResponse;
import com.tripsync.user.entity.AccountStatus;
import com.tripsync.user.entity.User;
import com.tripsync.user.exception.DuplicateEmailException;
import com.tripsync.user.exception.InvalidPasswordException;
import com.tripsync.user.repository.UserRepository;

@Service
public class UserService
{
    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder)
    {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(RegisterRequest request)
    {
        // 1. Normalize email
        String email = request.email()
                .strip()
                .toLowerCase(Locale.ROOT);

        // 2. Check duplicate email
        if (userRepository.findByEmail(email).isPresent())
        {
            throw new  DuplicateEmailException("Email already registered");
        }

        // 3. Validate BCrypt password byte limit
        if (request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72)
        {
            throw new InvalidPasswordException("Password must not exceed 72 bytes");
        }

        // 4. Create User object
        User user = new User();

        user.setFullName(request.fullName().strip());

        user.setEmail(email);

        // 5. Encode password
        user.setPasswordHash(
                passwordEncoder.encode(request.password())
        );

        // 6. Save user
        User savedUser = userRepository.save(user);

        // 7. Convert Entity into Response DTO
        return UserResponse.from(savedUser);
    }
    
    
    @Transactional
    public void changePassword(String email, ChangePasswordRequest request) {

        // 1. Find user by email
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        ));

        // 2. Check account status
        if (user.getStatus() != AccountStatus.ACTIVE) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Account is not active"
            );
        }

        // 3. Validate BCrypt password byte limit
        if (request.currentPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72 ||
            request.newPassword()
                .getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Password must not exceed 72 bytes"
            );
        }

        // 4. Verify current password
        if (!passwordEncoder.matches(
                request.currentPassword(), user.getPasswordHash())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Current password is incorrect"
            );
        }

        // 5. Check if new password is same as current password
        if (passwordEncoder.matches(
                request.newPassword(), user.getPasswordHash())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "New password must be different from current password"
            );
        }

        // 6. Hash new password
        user.setPasswordHash(
                passwordEncoder.encode(request.newPassword())
        );

        // 7. Save updated user
        userRepository.save(user);
    }
    
    
    
    
}