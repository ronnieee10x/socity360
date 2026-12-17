package com.society360.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * End-to-end HTTP integration tests verifying authentication, RBAC,
 * pending-KYC enforcement, suspended-tenant lockouts, cross-tenant isolation,
 * intra-society cross-flat IDOR prevention, facility 409 conflicts,
 * visitor check-out validation, password reset, notice reads, and full workflows.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional
public class Society360IntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private record SessionTokens(String accessToken, String refreshToken, UUID userId, UUID societyId, String role, String status, boolean mustChangePassword) {}

    private record PropertySetup(UUID societyId, UUID buildingId, UUID wingId, UUID flat101Id, UUID flat102Id) {}

    private SessionTokens login(String email, String password) throws Exception {
        Map<String, Object> body = Map.of("email", email, "password", password);
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode data = objectMapper.readTree(res.getResponse().getContentAsString()).path("data");
        JsonNode user = data.path("user");
        return new SessionTokens(
                data.path("accessToken").asText(),
                data.path("refreshToken").asText(),
                UUID.fromString(user.path("id").asText()),
                user.hasNonNull("societyId") ? UUID.fromString(user.path("societyId").asText()) : null,
                user.path("role").asText(),
                user.path("status").asText(),
                user.path("mustChangePassword").asBoolean(false)
        );
    }

    private SessionTokens superAdminLogin() throws Exception {
        String initialPass = "TestBootstrapAdmin@123";
        String rotatedPass = "RotatedSuperPass@456";

        MvcResult attempt = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "superadmin@society360.com",
                                "password", initialPass
                        ))))
                .andReturn();

        if (attempt.getResponse().getStatus() != 200) {
            return login("superadmin@society360.com", rotatedPass);
        }

        JsonNode data = objectMapper.readTree(attempt.getResponse().getContentAsString()).path("data");
        String accessToken = data.path("accessToken").asText();
        if (data.path("user").path("mustChangePassword").asBoolean(false)) {
            mockMvc.perform(post("/api/v1/auth/change-password")
                            .header("Authorization", "Bearer " + accessToken)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(Map.of(
                                    "currentPassword", initialPass,
                                    "newPassword", rotatedPass
                            ))))
                    .andExpect(status().isOk());
            return login("superadmin@society360.com", rotatedPass);
        }

        JsonNode user = data.path("user");
        return new SessionTokens(
                accessToken,
                data.path("refreshToken").asText(),
                UUID.fromString(user.path("id").asText()),
                null,
                user.path("role").asText(),
                user.path("status").asText(),
                false
        );
    }

    private UUID applyAndApproveSociety(String suffix, String adminEmail, String adminPassword) throws Exception {
        Map<String, Object> applyReq = new LinkedHashMap<>();
        applyReq.put("societyName", "Integration Heights " + suffix);
        applyReq.put("registrationNumber", "REG-IT-" + suffix);
        applyReq.put("addressLine", "100 Integration Blvd");
        applyReq.put("city", "Pune");
        applyReq.put("state", "Maharashtra");
        applyReq.put("pinCode", "411001");
        applyReq.put("buildingCount", 2);
        applyReq.put("flatCount", 24);
        applyReq.put("applicantName", "Admin " + suffix);
        applyReq.put("applicantEmail", adminEmail);
        applyReq.put("applicantPhone", "+91 9900011122");
        applyReq.put("documentUrl", "https://example.org/deed-" + suffix + ".pdf");

        MvcResult applyRes = mockMvc.perform(post("/api/v1/societies/apply")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(applyReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andReturn();

        UUID appId = UUID.fromString(
                objectMapper.readTree(applyRes.getResponse().getContentAsString()).path("data").path("id").asText()
        );

        SessionTokens superAdmin = superAdminLogin();
        MvcResult approveRes = mockMvc.perform(post("/api/v1/super-admin/applications/" + appId + "/approve")
                        .header("Authorization", "Bearer " + superAdmin.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("adminPassword", adminPassword))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ACTIVE"))
                .andReturn();

        return UUID.fromString(
                objectMapper.readTree(approveRes.getResponse().getContentAsString()).path("data").path("id").asText()
        );
    }

    private PropertySetup setupSocietyProperty(String adminToken, UUID societyId, String flatPrefix) throws Exception {
        MvcResult bRes = mockMvc.perform(post("/api/v1/buildings")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Tower " + flatPrefix,
                                "totalFloors", 5,
                                "description", "Main residential tower"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID buildingId = UUID.fromString(objectMapper.readTree(bRes.getResponse().getContentAsString()).path("data").path("id").asText());

        MvcResult wRes = mockMvc.perform(post("/api/v1/buildings/" + buildingId + "/wings")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", "Wing " + flatPrefix))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID wingId = UUID.fromString(objectMapper.readTree(wRes.getResponse().getContentAsString()).path("data").path("id").asText());

        UUID flat101 = createFlat(adminToken, buildingId, wingId, flatPrefix + "-101", 1);
        UUID flat102 = createFlat(adminToken, buildingId, wingId, flatPrefix + "-102", 1);
        return new PropertySetup(societyId, buildingId, wingId, flat101, flat102);
    }

    private UUID createFlat(String adminToken, UUID buildingId, UUID wingId, String flatNumber, int floor) throws Exception {
        Map<String, Object> req = new LinkedHashMap<>();
        req.put("buildingId", buildingId);
        req.put("wingId", wingId);
        req.put("flatNumber", flatNumber);
        req.put("floorNumber", floor);
        req.put("flatType", "2BHK");
        req.put("squareFeet", new BigDecimal("1150.00"));

        MvcResult res = mockMvc.perform(post("/api/v1/flats")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();

        return UUID.fromString(objectMapper.readTree(res.getResponse().getContentAsString()).path("data").path("id").asText());
    }

    private UUID createStaff(String adminToken, String name, String email, String password, String role) throws Exception {
        Map<String, Object> req = Map.of(
                "fullName", name,
                "email", email,
                "phone", "+91 9822000111",
                "password", password,
                "role", role
        );
        MvcResult res = mockMvc.perform(post("/api/v1/users")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andReturn();
        return UUID.fromString(objectMapper.readTree(res.getResponse().getContentAsString()).path("data").path("id").asText());
    }

    private SessionTokens registerAndApproveResident(
            String adminToken,
            UUID societyId,
            UUID flatId,
            String name,
            String email,
            String password,
            String occupancyType
    ) throws Exception {
        Map<String, Object> regReq = Map.of(
                "fullName", name,
                "email", email,
                "phone", "+91 9811122233",
                "password", password,
                "societyId", societyId
        );
        MvcResult regRes = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(regReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.user.status").value("PENDING_VERIFICATION"))
                .andReturn();

        JsonNode regData = objectMapper.readTree(regRes.getResponse().getContentAsString()).path("data");
        String pendingToken = regData.path("accessToken").asText();
        String refreshToken = regData.path("refreshToken").asText();

        MvcResult joinRes = mockMvc.perform(post("/api/v1/residents/join-request")
                        .header("Authorization", "Bearer " + pendingToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "flatId", flatId,
                                "occupancyType", occupancyType,
                                "documentProofUrl", "https://example.org/kyc.pdf"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andReturn();

        UUID occupancyId = UUID.fromString(
                objectMapper.readTree(joinRes.getResponse().getContentAsString()).path("data").path("id").asText()
        );

        mockMvc.perform(post("/api/v1/residents/verifications/" + occupancyId + "/decision")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("decision", "APPROVED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"));

        MvcResult refRes = mockMvc.perform(post("/api/v1/auth/refresh-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("refreshToken", refreshToken))))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode refData = objectMapper.readTree(refRes.getResponse().getContentAsString()).path("data");
        JsonNode user = refData.path("user");
        assertEquals("ACTIVE", user.path("status").asText());
        return new SessionTokens(
                refData.path("accessToken").asText(),
                refData.path("refreshToken").asText(),
                UUID.fromString(user.path("id").asText()),
                UUID.fromString(user.path("societyId").asText()),
                user.path("role").asText(),
                user.path("status").asText(),
                user.path("mustChangePassword").asBoolean(false)
        );
    }

    @Test
    void unauthenticatedRequestsRejectedAndPublicHealthEndpointRespondsUp() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(jsonPath("$.database").value("UP"));

        mockMvc.perform(get("/api/v1/buildings"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/super-admin/societies"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void pendingVerificationResidentIsBlockedFromOperationsUntilApproved() throws Exception {
        UUID socId = applyAndApproveSociety("KYC1", "admin-kyc1@test.com", "AdminPass@123");
        SessionTokens admin = login("admin-kyc1@test.com", "AdminPass@123");
        PropertySetup prop = setupSocietyProperty(admin.accessToken(), socId, "K");

        MvcResult regRes = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Pending Resident",
                                "email", "pending-kyc@test.com",
                                "phone", "+91 9812345678",
                                "password", "Resident@123",
                                "societyId", socId
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.user.status").value("PENDING_VERIFICATION"))
                .andReturn();

        JsonNode regData = objectMapper.readTree(regRes.getResponse().getContentAsString()).path("data");
        String pendingToken = regData.path("accessToken").asText();
        String refreshToken = regData.path("refreshToken").asText();

        // Operational APIs and refresh-token MUST be blocked (403) before Society Admin verifies KYC
        mockMvc.perform(get("/api/v1/facilities")
                        .header("Authorization", "Bearer " + pendingToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/notices")
                        .header("Authorization", "Bearer " + pendingToken))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/auth/refresh-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("refreshToken", refreshToken))))
                .andExpect(status().isForbidden());

        // Onboarding & auth/me endpoints MUST be permitted for KYC completion
        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + pendingToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/residents/onboarding-flats?societyId=" + socId)
                        .header("Authorization", "Bearer " + pendingToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));

        MvcResult joinRes = mockMvc.perform(post("/api/v1/residents/join-request")
                        .header("Authorization", "Bearer " + pendingToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "flatId", prop.flat101Id(),
                                "occupancyType", "OWNER",
                                "documentProofUrl", "https://example.org/deed.pdf"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();

        UUID occId = UUID.fromString(objectMapper.readTree(joinRes.getResponse().getContentAsString()).path("data").path("id").asText());

        mockMvc.perform(post("/api/v1/residents/verifications/" + occId + "/decision")
                        .header("Authorization", "Bearer " + admin.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("decision", "APPROVED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"));

        // Refreshing token mints new ACTIVE JWT with upgraded FLAT_OWNER role
        MvcResult refRes = mockMvc.perform(post("/api/v1/auth/refresh-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("refreshToken", refreshToken))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.user.role").value("FLAT_OWNER"))
                .andExpect(jsonPath("$.data.user.status").value("ACTIVE"))
                .andReturn();

        String activeToken = objectMapper.readTree(refRes.getResponse().getContentAsString()).path("data").path("accessToken").asText();

        mockMvc.perform(get("/api/v1/facilities")
                        .header("Authorization", "Bearer " + activeToken))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/residents/my-occupancy")
                        .header("Authorization", "Bearer " + activeToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.flatNumber").value("K-101"));
    }

    @Test
    void registerRequiresActiveExistingSocietyAndSuspendedUserCannotRefresh() throws Exception {
        // Missing societyId -> 400
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "No Society User",
                                "email", "nosoc@test.com",
                                "phone", "+91 9812345000",
                                "password", "Resident@123"
                        ))))
                .andExpect(status().isBadRequest());

        // Nonexistent societyId -> 404
        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Unknown Society User",
                                "email", "unknownsoc@test.com",
                                "phone", "+91 9812345001",
                                "password", "Resident@123",
                                "societyId", UUID.randomUUID()
                        ))))
                .andExpect(status().isNotFound());

        // Create active society, suspend it, verify registration fails -> 400
        UUID socId = applyAndApproveSociety("REGCHK", "admin-regchk@test.com", "AdminPass@123");
        SessionTokens admin = login("admin-regchk@test.com", "AdminPass@123");
        UUID guardId = createStaff(admin.accessToken(), "Guard Check", "guard-regchk@test.com", "Guard@123", "SECURITY_GUARD");
        SessionTokens guard = login("guard-regchk@test.com", "Guard@123");

        // Suspend guard -> existing JWT rejected (403) and refresh-token rejected (403)
        mockMvc.perform(patch("/api/v1/users/" + guardId + "/status")
                        .header("Authorization", "Bearer " + admin.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "SUSPENDED"))))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/visitors/active")
                        .header("Authorization", "Bearer " + guard.accessToken()))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/auth/refresh-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("refreshToken", guard.refreshToken()))))
                .andExpect(status().isForbidden());

        // Suspend society -> new registration MUST fail (400)
        SessionTokens superAdmin = superAdminLogin();
        mockMvc.perform(patch("/api/v1/super-admin/societies/" + socId + "/status")
                        .header("Authorization", "Bearer " + superAdmin.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("status", "SUSPENDED", "reason", "Audit"))))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fullName", "Suspended Soc Resident",
                                "email", "suspreg@test.com",
                                "phone", "+91 9812345002",
                                "password", "Resident@123",
                                "societyId", socId
                        ))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void crossRoleRbacAndCrossTenantIsolationEnforcedOverHttp() throws Exception {
        UUID socAId = applyAndApproveSociety("ISOA", "admin-isoa@test.com", "AdminPass@123");
        SessionTokens adminA = login("admin-isoa@test.com", "AdminPass@123");
        PropertySetup propA = setupSocietyProperty(adminA.accessToken(), socAId, "A");

        createStaff(adminA.accessToken(), "Guard A", "guard-isoa@test.com", "Guard@123", "SECURITY_GUARD");
        SessionTokens guardA = login("guard-isoa@test.com", "Guard@123");

        createStaff(adminA.accessToken(), "Tech A", "tech-isoa@test.com", "Tech@123", "MAINTENANCE_STAFF");
        SessionTokens techA = login("tech-isoa@test.com", "Tech@123");

        SessionTokens ownerA = registerAndApproveResident(
                adminA.accessToken(), socAId, propA.flat101Id(),
                "Owner A", "owner-isoa@test.com", "Owner@123", "OWNER"
        );

        UUID socBId = applyAndApproveSociety("ISOB", "admin-isob@test.com", "AdminPass@123");
        SessionTokens adminB = login("admin-isob@test.com", "AdminPass@123");
        setupSocietyProperty(adminB.accessToken(), socBId, "B");

        // Role-based access rejections (403)
        mockMvc.perform(post("/api/v1/buildings")
                        .header("Authorization", "Bearer " + ownerA.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("name", "Illegal", "totalFloors", 2))))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/finance/invoices")
                        .header("Authorization", "Bearer " + guardA.accessToken()))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/v1/notices")
                        .header("Authorization", "Bearer " + techA.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Unauthorized Notice",
                                "content", "Should fail",
                                "noticeType", "GENERAL"
                        ))))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/super-admin/societies")
                        .header("Authorization", "Bearer " + adminA.accessToken()))
                .andExpect(status().isForbidden());

        // Cross-tenant isolation: Society B Admin cannot inspect or update Society A's flat
        mockMvc.perform(get("/api/v1/flats/" + propA.flat101Id())
                        .header("Authorization", "Bearer " + adminB.accessToken()))
                .andExpect(status().isNotFound());
    }

    @Test
    void intraSocietyCrossFlatIdorRejectedForComplaintsFacilitiesAndPayments() throws Exception {
        UUID socId = applyAndApproveSociety("IDOR1", "admin-idor@test.com", "AdminPass@123");
        SessionTokens admin = login("admin-idor@test.com", "AdminPass@123");
        PropertySetup prop = setupSocietyProperty(admin.accessToken(), socId, "D");

        // Create facility & generate invoices
        MvcResult facRes = mockMvc.perform(post("/api/v1/facilities")
                        .header("Authorization", "Bearer " + admin.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Clubhouse Hall",
                                "capacity", 50,
                                "bookingChargePerHour", 250,
                                "openingTime", "06:00:00",
                                "closingTime", "22:00:00"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID facilityId = UUID.fromString(objectMapper.readTree(facRes.getResponse().getContentAsString()).path("data").path("id").asText());

        SessionTokens owner1 = registerAndApproveResident(
                admin.accessToken(), socId, prop.flat101Id(),
                "Owner Flat 101", "owner1-idor@test.com", "Pass@123", "OWNER"
        );
        SessionTokens owner2 = registerAndApproveResident(
                admin.accessToken(), socId, prop.flat102Id(),
                "Owner Flat 102", "owner2-idor@test.com", "Pass@123", "OWNER"
        );

        // Generate invoices for society
        mockMvc.perform(post("/api/v1/finance/invoices/generate-batch")
                        .header("Authorization", "Bearer " + admin.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "billingMonth", "DEC-2026",
                                "baseAmount", 3500,
                                "dueDate", LocalDate.now().plusDays(15).toString(),
                                "description", "Monthly Maintenance"
                        ))))
                .andExpect(status().isCreated());

        // Fetch Owner 1's invoice ID
        MvcResult invRes = mockMvc.perform(get("/api/v1/finance/invoices/my")
                        .header("Authorization", "Bearer " + owner1.accessToken()))
                .andExpect(status().isOk())
                .andReturn();
        UUID flat101InvoiceId = UUID.fromString(
                objectMapper.readTree(invRes.getResponse().getContentAsString()).path("data").get(0).path("id").asText()
        );

        // Owner 1 files complaint for Flat 101
        MvcResult compRes = mockMvc.perform(post("/api/v1/complaints")
                        .header("Authorization", "Bearer " + owner1.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "flatId", prop.flat101Id(),
                                "title", "Pipe Leakage",
                                "category", "PLUMBING",
                                "priority", "HIGH",
                                "description", "Kitchen sink pipe leaking"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID flat101ComplaintId = UUID.fromString(
                objectMapper.readTree(compRes.getResponse().getContentAsString()).path("data").path("id").asText()
        );

        // Owner 2 (Flat 102) MUST receive 403 trying to file complaint on Flat 101
        mockMvc.perform(post("/api/v1/complaints")
                        .header("Authorization", "Bearer " + owner2.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "flatId", prop.flat101Id(),
                                "title", "Spoofed Complaint",
                                "category", "PLUMBING",
                                "priority", "LOW",
                                "description", "Should fail IDOR"
                        ))))
                .andExpect(status().isForbidden());

        // Owner 2 MUST receive 403 reading Flat 101's complaint
        mockMvc.perform(get("/api/v1/complaints/" + flat101ComplaintId)
                        .header("Authorization", "Bearer " + owner2.accessToken()))
                .andExpect(status().isForbidden());

        // Owner 2 MUST receive 403 booking facility for Flat 101
        mockMvc.perform(post("/api/v1/facilities/bookings")
                        .header("Authorization", "Bearer " + owner2.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "facilityId", facilityId,
                                "flatId", prop.flat101Id(),
                                "bookingDate", LocalDate.now().plusDays(1).toString(),
                                "startTime", "10:00:00",
                                "endTime", "12:00:00"
                        ))))
                .andExpect(status().isForbidden());

        // Owner 2 MUST receive 403 paying Flat 101's invoice
        mockMvc.perform(post("/api/v1/finance/payments/simulate")
                        .header("Authorization", "Bearer " + owner2.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "invoiceId", flat101InvoiceId,
                                "paymentMethod", "UPI",
                                "paymentAccountOrVpa", "attacker@okicici"
                        ))))
                .andExpect(status().isForbidden());
    }

    @Test
    void facilityDoubleBookingReturnsHttpConflict409() throws Exception {
        UUID socId = applyAndApproveSociety("FAC409", "admin-fac@test.com", "AdminPass@123");
        SessionTokens admin = login("admin-fac@test.com", "AdminPass@123");
        PropertySetup prop = setupSocietyProperty(admin.accessToken(), socId, "F");

        MvcResult facRes = mockMvc.perform(post("/api/v1/facilities")
                        .header("Authorization", "Bearer " + admin.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "Badminton Court 1",
                                "capacity", 4,
                                "bookingChargePerHour", 150,
                                "openingTime", "06:00:00",
                                "closingTime", "22:00:00"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        UUID facilityId = UUID.fromString(objectMapper.readTree(facRes.getResponse().getContentAsString()).path("data").path("id").asText());

        SessionTokens owner1 = registerAndApproveResident(
                admin.accessToken(), socId, prop.flat101Id(),
                "Owner One", "owner1-fac@test.com", "Pass@123", "OWNER"
        );
        SessionTokens owner2 = registerAndApproveResident(
                admin.accessToken(), socId, prop.flat102Id(),
                "Owner Two", "owner2-fac@test.com", "Pass@123", "OWNER"
        );

        String targetDate = LocalDate.now().plusDays(2).toString();

        mockMvc.perform(post("/api/v1/facilities/bookings")
                        .header("Authorization", "Bearer " + owner1.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "facilityId", facilityId,
                                "flatId", prop.flat101Id(),
                                "bookingDate", targetDate,
                                "startTime", "10:00:00",
                                "endTime", "12:00:00"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("CONFIRMED"));

        // Overlapping booking MUST return exact HTTP 409 CONFLICT
        mockMvc.perform(post("/api/v1/facilities/bookings")
                        .header("Authorization", "Bearer " + owner2.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "facilityId", facilityId,
                                "flatId", prop.flat102Id(),
                                "bookingDate", targetDate,
                                "startTime", "11:00:00",
                                "endTime", "13:00:00"
                        ))))
                .andExpect(status().isConflict());

        // Adjacent non-overlapping slot succeeds (201)
        mockMvc.perform(post("/api/v1/facilities/bookings")
                        .header("Authorization", "Bearer " + owner2.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "facilityId", facilityId,
                                "flatId", prop.flat102Id(),
                                "bookingDate", targetDate,
                                "startTime", "12:00:00",
                                "endTime", "14:00:00"
                        ))))
                .andExpect(status().isCreated());
    }

    @Test
    void visitorLifecycleWalkInApprovalAndDuplicateCheckOutRejectedWith400() throws Exception {
        UUID socId = applyAndApproveSociety("VIS1", "admin-vis@test.com", "AdminPass@123");
        SessionTokens admin = login("admin-vis@test.com", "AdminPass@123");
        PropertySetup prop = setupSocietyProperty(admin.accessToken(), socId, "V");

        createStaff(admin.accessToken(), "Main Gate Guard", "guard-vis@test.com", "Guard@123", "SECURITY_GUARD");
        SessionTokens guard = login("guard-vis@test.com", "Guard@123");

        SessionTokens owner = registerAndApproveResident(
                admin.accessToken(), socId, prop.flat101Id(),
                "Resident Host", "owner-vis@test.com", "Pass@123", "OWNER"
        );

        // Pre-approved pass check-in -> check-out -> duplicate check-out fails (400)
        MvcResult passRes = mockMvc.perform(post("/api/v1/visitors/pre-approve")
                        .header("Authorization", "Bearer " + owner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "flatId", prop.flat101Id(),
                                "visitorName", "Ramesh Guest",
                                "phoneNumber", "+91 9876500001",
                                "purpose", "GUEST",
                                "vehicleNumber", "MH12AA1234"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode passData = objectMapper.readTree(passRes.getResponse().getContentAsString()).path("data");
        String pin = passData.path("passCode").asText();
        String visitorId = passData.path("id").asText();
        assertEquals(6, pin.length());

        mockMvc.perform(post("/api/v1/visitors/check-in")
                        .header("Authorization", "Bearer " + guard.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("passCode", pin))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CHECKED_IN"));

        mockMvc.perform(post("/api/v1/visitors/" + visitorId + "/check-out")
                        .header("Authorization", "Bearer " + guard.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CHECKED_OUT"));

        mockMvc.perform(post("/api/v1/visitors/" + visitorId + "/check-out")
                        .header("Authorization", "Bearer " + guard.accessToken()))
                .andExpect(status().isBadRequest());

        // Guard walk-in requiring resident approval -> resident approves -> guard checks in via visitorId
        MvcResult walkinRes = mockMvc.perform(post("/api/v1/visitors/check-in")
                        .header("Authorization", "Bearer " + guard.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "flatId", prop.flat101Id(),
                                "visitorName", "Courier Walkin",
                                "phoneNumber", "+91 9876500002",
                                "purpose", "DELIVERY",
                                "requireResidentApproval", true
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PENDING_APPROVAL"))
                .andReturn();

        String walkinId = objectMapper.readTree(walkinRes.getResponse().getContentAsString()).path("data").path("id").asText();

        mockMvc.perform(post("/api/v1/visitors/" + walkinId + "/decision")
                        .header("Authorization", "Bearer " + owner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("decision", "APPROVED"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"));

        mockMvc.perform(post("/api/v1/visitors/check-in")
                        .header("Authorization", "Bearer " + guard.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("visitorId", walkinId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CHECKED_IN"));
    }

    @Test
    void suspendedSocietyBlocksExistingTokensAndLoginsUntilReactivated() throws Exception {
        UUID socId = applyAndApproveSociety("SUSP1", "admin-susp@test.com", "AdminPass@123");
        SessionTokens admin = login("admin-susp@test.com", "AdminPass@123");
        SessionTokens superAdmin = superAdminLogin();

        // Also test Super Admin request-info workflow on another application
        Map<String, Object> app2Req = new LinkedHashMap<>();
        app2Req.put("societyName", "Pending Docs Enclave");
        app2Req.put("registrationNumber", "REG-DOCS-99");
        app2Req.put("addressLine", "5 Link Rd");
        app2Req.put("city", "Pune");
        app2Req.put("state", "MH");
        app2Req.put("pinCode", "411005");
        app2Req.put("buildingCount", 1);
        app2Req.put("flatCount", 10);
        app2Req.put("applicantName", "Rep Docs");
        app2Req.put("applicantEmail", "rep-docs@test.com");
        app2Req.put("applicantPhone", "+91 9000000001");

        MvcResult app2Res = mockMvc.perform(post("/api/v1/societies/apply")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(app2Req)))
                .andExpect(status().isCreated())
                .andReturn();
        UUID app2Id = UUID.fromString(objectMapper.readTree(app2Res.getResponse().getContentAsString()).path("data").path("id").asText());

        mockMvc.perform(post("/api/v1/super-admin/applications/" + app2Id + "/request-info")
                        .header("Authorization", "Bearer " + superAdmin.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("reason", "Attach PAN copy of society"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ADDITIONAL_INFORMATION_REQUIRED"));

        // Suspend active society
        mockMvc.perform(patch("/api/v1/super-admin/societies/" + socId + "/status")
                        .header("Authorization", "Bearer " + superAdmin.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "status", "SUSPENDED",
                                "reason", "Routine compliance hold"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("SUSPENDED"));

        // Existing valid JWT immediately rejected with 403
        mockMvc.perform(get("/api/v1/buildings")
                        .header("Authorization", "Bearer " + admin.accessToken()))
                .andExpect(status().isForbidden());

        // New login rejected with 403 while suspended
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "admin-susp@test.com",
                                "password", "AdminPass@123"
                        ))))
                .andExpect(status().isForbidden());

        // Reactivate society
        mockMvc.perform(patch("/api/v1/super-admin/societies/" + socId + "/status")
                        .header("Authorization", "Bearer " + superAdmin.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "status", "ACTIVE",
                                "reason", "Compliance cleared"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ACTIVE"));

        // Admin token & login work again
        mockMvc.perform(get("/api/v1/buildings")
                        .header("Authorization", "Bearer " + admin.accessToken()))
                .andExpect(status().isOk());
    }

    @Test
    void fullEndToEndWorkflowComplaintsMaintenanceInvoicesNoticesAndPasswordReset() throws Exception {
        UUID socId = applyAndApproveSociety("E2E", "admin-e2e@test.com", "AdminPass@123");
        SessionTokens admin = login("admin-e2e@test.com", "AdminPass@123");
        PropertySetup prop = setupSocietyProperty(admin.accessToken(), socId, "E");

        UUID techId = createStaff(admin.accessToken(), "Plumber Raj", "tech-e2e@test.com", "Tech@123", "MAINTENANCE_STAFF");
        SessionTokens tech = login("tech-e2e@test.com", "Tech@123");

        SessionTokens owner = registerAndApproveResident(
                admin.accessToken(), socId, prop.flat101Id(),
                "Ananya Sharma", "owner-e2e@test.com", "OldPass@123", "OWNER"
        );

        // 1. Complaint -> Assign to Staff -> In Progress -> Resolved
        MvcResult compRes = mockMvc.perform(post("/api/v1/complaints")
                        .header("Authorization", "Bearer " + owner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "flatId", prop.flat101Id(),
                                "title", "Bathroom Tap Dripping",
                                "category", "PLUMBING",
                                "priority", "MEDIUM",
                                "description", "Main tap washer needs replacement"
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String complaintId = objectMapper.readTree(compRes.getResponse().getContentAsString()).path("data").path("id").asText();

        mockMvc.perform(put("/api/v1/complaints/" + complaintId + "/assign")
                        .header("Authorization", "Bearer " + admin.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("assignedToId", techId))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("ASSIGNED"));

        mockMvc.perform(put("/api/v1/complaints/" + complaintId + "/status")
                        .header("Authorization", "Bearer " + tech.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "status", "IN_PROGRESS",
                                "resolutionNotes", "Technician inspecting valve"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("IN_PROGRESS"));

        mockMvc.perform(put("/api/v1/complaints/" + complaintId + "/status")
                        .header("Authorization", "Bearer " + tech.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "status", "RESOLVED",
                                "resolutionNotes", "Washer replaced and pressure verified"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("RESOLVED"));

        // 2. Notice Publish & Read Tracking
        MvcResult noticeRes = mockMvc.perform(post("/api/v1/notices")
                        .header("Authorization", "Bearer " + admin.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "title", "Annual General Meeting",
                                "content", "AGM scheduled this Sunday at Clubhouse.",
                                "noticeType", "EVENT",
                                "priority", "NORMAL"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.readCount").value(0))
                .andReturn();
        String noticeId = objectMapper.readTree(noticeRes.getResponse().getContentAsString()).path("data").path("id").asText();

        mockMvc.perform(post("/api/v1/notices/" + noticeId + "/read")
                        .header("Authorization", "Bearer " + owner.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.read").value(true))
                .andExpect(jsonPath("$.data.readCount").value(greaterThanOrEqualTo(1)));

        // 3. Batch Invoice -> Simulated Payment -> Receipt Retrieval
        mockMvc.perform(post("/api/v1/finance/invoices/generate-batch")
                        .header("Authorization", "Bearer " + admin.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "billingMonth", "DEC-2026",
                                "baseAmount", 4200,
                                "dueDate", LocalDate.now().plusDays(10).toString(),
                                "description", "December Society Maintenance"
                        ))))
                .andExpect(status().isCreated());

        MvcResult myInv = mockMvc.perform(get("/api/v1/finance/invoices/my")
                        .header("Authorization", "Bearer " + owner.accessToken()))
                .andExpect(status().isOk())
                .andReturn();
        String invoiceId = objectMapper.readTree(myInv.getResponse().getContentAsString()).path("data").get(0).path("id").asText();

        MvcResult payRes = mockMvc.perform(post("/api/v1/finance/payments/simulate")
                        .header("Authorization", "Bearer " + owner.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "invoiceId", invoiceId,
                                "paymentMethod", "UPI",
                                "paymentAccountOrVpa", "ananya@okaxis"
                        ))))
                .andExpect(status().isOk())
                .andReturn();

        String receiptNumber = objectMapper.readTree(payRes.getResponse().getContentAsString()).path("data").path("receiptNumber").asText();
        assertFalse(receiptNumber.isBlank());

        mockMvc.perform(get("/api/v1/finance/receipts/" + receiptNumber)
                        .header("Authorization", "Bearer " + owner.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.receiptNumber").value(receiptNumber));

        // 4. Forgot Password & Reset Flow
        MvcResult forgotRes = mockMvc.perform(post("/api/v1/auth/forgot-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", "owner-e2e@test.com"))))
                .andExpect(status().isOk())
                .andReturn();

        String resetToken = objectMapper.readTree(forgotRes.getResponse().getContentAsString())
                .path("data").path("devResetToken").asText();
        assertFalse(resetToken.isBlank());

        mockMvc.perform(post("/api/v1/auth/reset-password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "token", resetToken,
                                "newPassword", "NewSecure@789"
                        ))))
                .andExpect(status().isOk());

        // Old password fails with 401; new password succeeds
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "owner-e2e@test.com",
                                "password", "OldPass@123"
                        ))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        // Unknown email also fails cleanly with 401 JSON
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "nonexistent-user@test.com",
                                "password", "AnyPassword@123"
                        ))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        login("owner-e2e@test.com", "NewSecure@789");
    }

    @Test
    void tokenTypingRejectsRefreshTokenAsBearerAndAccessTokenAtRefreshEndpoint() throws Exception {
        SessionTokens superAdmin = superAdminLogin();

        // Using a refresh token in Authorization Bearer header MUST be rejected with 401 JSON
        mockMvc.perform(get("/api/v1/super-admin/societies")
                        .header("Authorization", "Bearer " + superAdmin.refreshToken()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));

        // Submitting an access token to /auth/refresh-token MUST be rejected with 401
        mockMvc.perform(post("/api/v1/auth/refresh-token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("refreshToken", superAdmin.accessToken()))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void superAdminMustChangeInitialBootstrapPasswordBeforeAccessingPlatformEndpoints() throws Exception {
        SessionTokens firstLogin = login("superadmin@society360.com", "TestBootstrapAdmin@123");
        assertTrue(firstLogin.mustChangePassword());

        // Super admin dashboard MUST be blocked until temporary password is changed
        mockMvc.perform(get("/api/v1/super-admin/dashboard")
                        .header("Authorization", "Bearer " + firstLogin.accessToken()))
                .andExpect(status().isForbidden());

        // /auth/me and /auth/change-password remain accessible
        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + firstLogin.accessToken()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.mustChangePassword").value(true));

        // Same password rejected
        mockMvc.perform(post("/api/v1/auth/change-password")
                        .header("Authorization", "Bearer " + firstLogin.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "currentPassword", "TestBootstrapAdmin@123",
                                "newPassword", "TestBootstrapAdmin@123"
                        ))))
                .andExpect(status().isBadRequest());

        // Valid new password clears mustChangePassword and unlocks access
        mockMvc.perform(post("/api/v1/auth/change-password")
                        .header("Authorization", "Bearer " + firstLogin.accessToken())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "currentPassword", "TestBootstrapAdmin@123",
                                "newPassword", "NewAdminSecret@789"
                        ))))
                .andExpect(status().isOk());

        SessionTokens nextLogin = login("superadmin@society360.com", "NewAdminSecret@789");
        assertFalse(nextLogin.mustChangePassword());

        mockMvc.perform(get("/api/v1/super-admin/dashboard")
                        .header("Authorization", "Bearer " + nextLogin.accessToken()))
                .andExpect(status().isOk());
    }
}
