package com.novabank.novabank.auth.service;


import com.novabank.novabank.auth.Dto.CreateUserRequest;
import com.novabank.novabank.auth.Dto.RegisterRequest;
import com.novabank.novabank.auth.Dto.UserResponse;
import com.novabank.novabank.auth.entity.AppUser;
import com.novabank.novabank.auth.entity.Role;
import com.novabank.novabank.auth.entity.RoleName;
import com.novabank.novabank.auth.repository.AppUserRepository;
import com.novabank.novabank.auth.repository.RoleRepository;
import com.novabank.novabank.shared.audit.Audited;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.novabank.novabank.shared.exception.ConflictException;
import com.novabank.novabank.shared.exception.ResourceNotFoundException;

import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class UserService {
    private final AppUserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder passwordEncoder;

    public UserService(AppUserRepository users, RoleRepository roles, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.roles = roles;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    @Audited(action = "USER_REGISTER", target = "#request.username()")
    public UserResponse register(RegisterRequest request) {
        return create(request.username(), request.email(), request.password(), RoleName.CLIENT);
    }

    @Transactional
    @Audited(action = "USER_CREATE", target = "#request.username()", details = "'role=' + #request.role()")
    public UserResponse create(CreateUserRequest request) {
        return create(request.username(), request.email(), request.password(), request.role());
    }

    public List<UserResponse> findAll() {
        return users.findAll().stream().map(UserResponse::from).toList();
    }

    public UserResponse findById(Long id) {
        return users.findById(id)
                .map(UserResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", String.valueOf(id)));
    }

    public UserResponse findByUsername(String username) {
        return users.findByUsername(username)
                .map(UserResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", username));
    }

    private UserResponse create(String username, String email, String rawPassword, RoleName roleName) {
        String normalizedEmail = email.toLowerCase(Locale.ROOT);

        if (users.existsByUsername(username)) {
            throw new ConflictException("USERNAME_ALREADY_EXISTS", "Ce nom d'utilisateur est déjà utilisé");
        }
        if (users.existsByEmail(normalizedEmail)) {
            throw new ConflictException("EMAIL_ALREADY_EXISTS", "Cette adresse e-mail est déjà utilisée");
        }

        Role role = roles.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Rôle", roleName.name()));

        AppUser user = new AppUser(username, normalizedEmail, passwordEncoder.encode(rawPassword));
        user.addRole(role);

        return UserResponse.from(users.save(user));
    }
    @Transactional
    @Audited(action = "USER_UNLOCK", target = "'user:' + #id")
    public UserResponse unlock(Long id) {
        AppUser user = users.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", String.valueOf(id)));
        user.unlock();
        return UserResponse.from(user);
    }


}
