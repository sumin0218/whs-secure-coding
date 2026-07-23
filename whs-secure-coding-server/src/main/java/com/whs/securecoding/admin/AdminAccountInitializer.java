package com.whs.securecoding.admin;

import com.whs.securecoding.user.User;
import com.whs.securecoding.user.UserRepository;
import com.whs.securecoding.user.UserRole;
import com.whs.securecoding.user.UserStatus;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * Seeds one admin account from app.admin.username/password (env ADMIN_USERNAME/
 * ADMIN_PASSWORD) if both are set and no such account exists yet — there is no
 * "promote to admin" flow, so this is the only way to get a first admin.
 */
@Component
public class AdminAccountInitializer implements ApplicationRunner {

    private final AdminBootstrapProperties properties;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminAccountInitializer(AdminBootstrapProperties properties,
                                    UserRepository userRepository,
                                    PasswordEncoder passwordEncoder) {
        this.properties = properties;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!StringUtils.hasText(properties.username()) || !StringUtils.hasText(properties.password())) {
            return;
        }
        if (userRepository.existsByUsername(properties.username())) {
            return;
        }
        userRepository.save(User.builder()
                .username(properties.username())
                .passwordHash(passwordEncoder.encode(properties.password()))
                .nickname("admin")
                .bio("")
                .points(0)
                .role(UserRole.ADMIN)
                .status(UserStatus.ACTIVE)
                .failedLoginAttempts(0)
                .build());
    }
}
