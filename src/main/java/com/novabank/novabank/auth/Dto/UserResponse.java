package com.novabank.novabank.auth.Dto;

import com.novabank.novabank.auth.entity.AppUser;
import com.novabank.novabank.auth.entity.UserStatus;

import java.util.List;

public record UserResponse(Long id, String username, String email, UserStatus status, List<String> roles) {
    public static UserResponse from(AppUser user){
        List<String> roleNames = user.getRoles().stream()
                .map(role -> role.getName().name())
                .sorted()
                .toList();
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getStatus(), roleNames);
    }
}
