package com.novabank.novabank.auth.Config;

import com.novabank.novabank.auth.entity.AppUser;
import com.novabank.novabank.auth.entity.Role;
import com.novabank.novabank.auth.entity.RoleName;
import com.novabank.novabank.auth.repository.AppUserRepository;
import com.novabank.novabank.auth.repository.RoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class AdminBootstrap implements ApplicationRunner {

    private static final Logger log =  LoggerFactory.getLogger(AdminBootstrap.class);

    private final AppUserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder passwordEncoder;
    private final String username;
    private final String email;
    private final String password;

    public AdminBootstrap(AppUserRepository users, RoleRepository roles, PasswordEncoder passwordEncoder,
                          @Value("${novabank.admin.username}") String username,
                          @Value("${novabank.admin.email}") String email,
                          @Value("${novabank.admin.password}") String password) {
        this.users = users;
        this.roles = roles;
        this.passwordEncoder = passwordEncoder;
        this.username = username;
        this.email = email;
        this.password = password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (users.existsByUsername(username)) {
            return;
        }
        Role adminRole = roles.findByName(RoleName.ADMIN).orElseThrow();
        AppUser admin = new AppUser(username, email, passwordEncoder.encode(password));
        admin.addRole(adminRole);
        users.save(admin);
        log.info("Compte administrateur '{}' créé");
    }
}
