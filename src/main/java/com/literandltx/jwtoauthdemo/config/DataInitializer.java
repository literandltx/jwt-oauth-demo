package com.literandltx.jwtoauthdemo.config;

import com.literandltx.jwtoauthdemo.model.Role;
import com.literandltx.jwtoauthdemo.model.RoleName;
import com.literandltx.jwtoauthdemo.repository.RoleRepository;
import com.literandltx.jwtoauthdemo.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
//@Profile("!test")
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        log.info("Starting data initialization...");

        initializeRoles();

        log.info("Data initialization completed.");
    }

    private void initializeRoles() {
        log.info("Starting role data initialization...");

        for (RoleName roleName : RoleName.values()) {
            roleRepository.findByName(roleName)
                    .orElseGet(() -> {
                        log.info("Role '{}' not found.", roleName);
                        Role newRole = roleRepository.save(new Role().setName(roleName));
                        log.info("Created new role: '{}'", roleName);
                        return newRole;
                    });
        }
    }

}
