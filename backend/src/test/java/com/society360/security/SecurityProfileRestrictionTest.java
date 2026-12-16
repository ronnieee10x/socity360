package com.society360.security;

import com.society360.controller.SimulatedPaymentController;
import com.society360.domain.auth.Role;
import com.society360.domain.auth.UserAccount;
import com.society360.repository.UserAccountRepository;
import com.society360.service.payment.PaymentGateway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Verifies that outside the explicit "dev" profile, H2 console and Swagger/OpenAPI endpoints
 * are never publicly permitted and Swagger requires PLATFORM_SUPER_ADMIN.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("nondev")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:nondev_sec;DB_CLOSE_DELAY=-1;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE",
        "spring.datasource.driverClassName=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.h2.console.enabled=false",
        "society360.jwt.secret=dGVzdC1vbmx5LXNvY2lldHkzNjAtc2VjcmV0LWtleS1mb3ItanVuaXQtaW50ZWdyYXRpb24tdGVzdHM=",
        "society360.superadmin.password=TestSuperAdmin@99"
})
@Transactional
class SecurityProfileRestrictionTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenProvider tokenProvider;

    @Autowired
    private UserAccountRepository userRepository;

    @Autowired
    private ApplicationContext applicationContext;

    @Test
    void nonDevProfileLocksDownH2ConsoleAndSwaggerFromPublicOrResidentAccess() throws Exception {
        assertTrue(applicationContext.getBeansOfType(PaymentGateway.class).isEmpty(),
                "SimulatedPaymentGateway must not exist outside dev/demo profiles");
        assertTrue(applicationContext.getBeansOfType(SimulatedPaymentController.class).isEmpty(),
                "SimulatedPaymentController must not exist outside dev/demo profiles");
        mockMvc.perform(get("/api-docs"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("X-Frame-Options", "DENY"));

        mockMvc.perform(get("/swagger-ui.html"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/h2-console/"))
                .andExpect(status().isUnauthorized());

        UserAccount resident = new UserAccount(
                null, "NonDev Resident", "nondev-res@test.com", "+919999999900", "hash", Role.FLAT_OWNER
        );
        resident.setStatus("ACTIVE");
        resident = userRepository.save(resident);

        String residentToken = tokenProvider.generateAccessToken(resident);
        mockMvc.perform(get("/api-docs")
                        .header("Authorization", "Bearer " + residentToken))
                .andExpect(status().isForbidden());

        UserAccount superAdmin = userRepository.findByEmail("superadmin@society360.com")
                .orElseThrow();
        superAdmin.setMustChangePassword(false);
        superAdmin = userRepository.save(superAdmin);
        String superAdminToken = tokenProvider.generateAccessToken(superAdmin);

        mockMvc.perform(get("/api-docs")
                        .header("Authorization", "Bearer " + superAdminToken))
                .andExpect(status().isOk());
    }
}
