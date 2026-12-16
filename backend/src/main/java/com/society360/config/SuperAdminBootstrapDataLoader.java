package com.society360.config;

import com.society360.domain.auth.Role;
import com.society360.domain.auth.UserAccount;
import com.society360.repository.UserAccountRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class SuperAdminBootstrapDataLoader implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(SuperAdminBootstrapDataLoader.class);

    private final UserAccountRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Environment environment;

    @Value("${society360.superadmin.email:superadmin@society360.com}")
    private String superAdminEmail;

    @Value("${society360.superadmin.password:}")
    private String superAdminPassword;

    @Value("${society360.superadmin.name:Platform Super Administrator}")
    private String superAdminName;

    @Value("${society360.superadmin.phone:+1-800-555-0199}")
    private String superAdminPhone;

    public SuperAdminBootstrapDataLoader(
            UserAccountRepository userRepository,
            PasswordEncoder passwordEncoder,
            Environment environment) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.environment = environment;
    }

    @Override
    public void run(String... args) {
        boolean isDev = environment.acceptsProfiles(Profiles.of("dev"));
        boolean passwordMissing = (superAdminPassword == null || superAdminPassword.isBlank());

        if (!isDev && passwordMissing) {
            throw new IllegalStateException(
                    "SUPERADMIN_PASSWORD environment variable must be set when starting outside the dev profile."
            );
        }

        if (userRepository.findByEmail(superAdminEmail).isPresent()) {
            logger.info("Platform Super Admin [{}] already exists. Skipping bootstrap initialization.", superAdminEmail);
            return;
        }

        if (passwordMissing) {
            logger.warn("SUPERADMIN_PASSWORD is not set in dev; skipping initial Platform Super Admin bootstrap.");
            return;
        }

        logger.info("Bootstrapping initial Platform Super Admin account [{}] (mustChangePassword=true)...", superAdminEmail);

        UserAccount superAdmin = new UserAccount(
                null, // Super Admin operates across all societies
                superAdminName,
                superAdminEmail,
                superAdminPhone,
                passwordEncoder.encode(superAdminPassword),
                Role.PLATFORM_SUPER_ADMIN
        );
        superAdmin.setStatus("ACTIVE");
        superAdmin.setMustChangePassword(true);

        userRepository.save(superAdmin);
        logger.info("Platform Super Admin [{}] initialized successfully. Password change required on first login.", superAdminEmail);
    }
}
