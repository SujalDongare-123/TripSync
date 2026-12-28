package com.tripsync.user.dto;

import java.time.LocalDateTime;

import com.tripsync.user.entity.AccountStatus;
import com.tripsync.user.entity.Role;
import com.tripsync.user.entity.User;

public record UserResponse(

        Long id,
        String fullName,
        String email,
        Role role,
        AccountStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt

)
{
    public static UserResponse from(User user)
    {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}