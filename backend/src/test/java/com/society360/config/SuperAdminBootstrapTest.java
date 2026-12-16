package com.society360.config;

import com.society360.domain.auth.Role;
import com.society360.domain.auth.UserAccount;
import com.society360.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.lang.reflect.Proxy;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class SuperAdminBootstrapTest {

    private UserAccountRepository stubRepo(AtomicReference<UserAccount> savedHolder) {
        return (UserAccountRepository) Proxy.newProxyInstance(
                UserAccountRepository.class.getClassLoader(),
                new Class<?>[]{UserAccountRepository.class},
                (proxy, method, args) -> {
                    return switch (method.getName()) {
                        case "findByEmail" -> Optional.ofNullable(savedHolder.get());
                        case "save" -> {
                            UserAccount u = (UserAccount) args[0];
                            savedHolder.set(u);
                            yield u;
                        }
                        default -> null;
                    };
                }
        );
    }

    @Test
    void failsStartupWhenPasswordUnsetOutsideDevProfile() {
        AtomicReference<UserAccount> saved = new AtomicReference<>();
        PasswordEncoder encoder = new BCryptPasswordEncoder(4);
        MockEnvironment env = new MockEnvironment().withProperty("dummy", "1");
        env.setActiveProfiles("prod");

        SuperAdminBootstrapDataLoader loader = new SuperAdminBootstrapDataLoader(stubRepo(saved), encoder, env);
        ReflectionTestUtils.setField(loader, "superAdminEmail", "superadmin@society360.com");
        ReflectionTestUtils.setField(loader, "superAdminPassword", "");
        ReflectionTestUtils.setField(loader, "superAdminName", "Admin");
        ReflectionTestUtils.setField(loader, "superAdminPhone", "+10000000000");

        IllegalStateException ex = assertThrows(IllegalStateException.class, loader::run);
        assertTrue(ex.getMessage().contains("SUPERADMIN_PASSWORD"));
    }

    @Test
    void setsMustChangePasswordWhenBootstrappingInitialSuperAdmin() {
        AtomicReference<UserAccount> saved = new AtomicReference<>();
        PasswordEncoder encoder = new BCryptPasswordEncoder(4);
        MockEnvironment env = new MockEnvironment();
        env.setActiveProfiles("prod");

        SuperAdminBootstrapDataLoader loader = new SuperAdminBootstrapDataLoader(stubRepo(saved), encoder, env);
        ReflectionTestUtils.setField(loader, "superAdminEmail", "superadmin@society360.com");
        ReflectionTestUtils.setField(loader, "superAdminPassword", "StrongInitialPass@999");
        ReflectionTestUtils.setField(loader, "superAdminName", "Admin");
        ReflectionTestUtils.setField(loader, "superAdminPhone", "+10000000000");

        loader.run();

        UserAccount created = saved.get();
        assertNotNull(created);
        assertEquals(Role.PLATFORM_SUPER_ADMIN, created.getRole());
        assertEquals("ACTIVE", created.getStatus());
        assertTrue(created.isMustChangePassword());
        assertTrue(encoder.matches("StrongInitialPass@999", created.getPasswordHash()));
    }

    @Test
    void skipsBootstrapWithoutFailingInDevIfPasswordOmitted() {
        AtomicReference<UserAccount> saved = new AtomicReference<>();
        PasswordEncoder encoder = new BCryptPasswordEncoder(4);
        MockEnvironment env = new MockEnvironment();
        env.setActiveProfiles("dev");

        SuperAdminBootstrapDataLoader loader = new SuperAdminBootstrapDataLoader(stubRepo(saved), encoder, env);
        ReflectionTestUtils.setField(loader, "superAdminEmail", "superadmin@society360.com");
        ReflectionTestUtils.setField(loader, "superAdminPassword", "");
        ReflectionTestUtils.setField(loader, "superAdminName", "Admin");
        ReflectionTestUtils.setField(loader, "superAdminPhone", "+10000000000");

        assertDoesNotThrow(() -> loader.run());
        assertNull(saved.get());
    }
}
