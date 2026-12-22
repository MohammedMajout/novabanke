package com.novabank.novabank.auth.repository;

import com.novabank.novabank.auth.entity.Role;
import com.novabank.novabank.auth.entity.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
}
