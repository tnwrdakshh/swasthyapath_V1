package com.swasthyapath.identity;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.swasthyapath.identity.dto.*;
import com.swasthyapath.identity.entity.AccountStatus;
import com.swasthyapath.identity.entity.Role;
import com.swasthyapath.identity.entity.RoleName;
import com.swasthyapath.identity.entity.User;
import com.swasthyapath.identity.repository.RoleRepository;
import com.swasthyapath.identity.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class IdentitySecurityIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanUp() {
        jdbcTemplate.execute("DELETE FROM notifications");
        jdbcTemplate.execute("DELETE FROM patient_documents");
        jdbcTemplate.execute("DELETE FROM appointments");
        jdbcTemplate.execute("DELETE FROM appointment_slots");
        jdbcTemplate.execute("DELETE FROM provider_blocked_dates");
        jdbcTemplate.execute("DELETE FROM provider_date_availabilities");
        jdbcTemplate.execute("DELETE FROM provider_schedules");
        jdbcTemplate.execute("DELETE FROM provider_facilities");
        jdbcTemplate.execute("DELETE FROM provider_specialties");
        jdbcTemplate.execute("DELETE FROM provider_qualifications");
        jdbcTemplate.execute("DELETE FROM provider_registrations");
        jdbcTemplate.execute("DELETE FROM provider_profiles");
        jdbcTemplate.execute("DELETE FROM healthcare_facilities");
        jdbcTemplate.execute("DELETE FROM refresh_tokens");
        jdbcTemplate.execute("DELETE FROM user_roles");
        jdbcTemplate.execute("DELETE FROM users");
    }

    @Test
    void registerPatientSuccessfullyAndHashesPassword() throws Exception {
        RegisterRequest request = new RegisterRequest(
                "Aarav Sharma",
                "aarav@example.com",
                "+919876543210",
                "SecurePass123!",
                null
        );

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.refreshToken").isNotEmpty())
                .andExpect(jsonPath("$.data.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.data.user.email").value("aarav@example.com"))
                .andExpect(jsonPath("$.data.user.accountStatus").value("ACTIVE"))
                .andExpect(jsonPath("$.data.user.roles[0]").value("PATIENT"));

        User saved = userRepository.findByEmailIgnoreCase("aarav@example.com").orElseThrow();
        assertThat(saved.getPasswordHash()).isNotEqualTo("SecurePass123!");
        assertThat(saved.getPasswordHash()).startsWith("$2");
        assertThat(passwordEncoder.matches("SecurePass123!", saved.getPasswordHash())).isTrue();
    }

    @Test
    void registerPrivilegeEscalationAttemptIsBlocked() throws Exception {
        for (RoleName privilegedRole : new RoleName[]{RoleName.PLATFORM_ADMIN, RoleName.HOSPITAL_ADMIN, RoleName.CLINIC_ADMIN}) {
            RegisterRequest request = new RegisterRequest(
                    "Attacker",
                    "attacker_" + privilegedRole.name().toLowerCase() + "@example.com",
                    null,
                    "SecurePass123!",
                    privilegedRole
            );

            mockMvc.perform(post("/api/v1/auth/register")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.error").value("FORBIDDEN"));
        }
    }

    @Test
    void loginWithValidAndInvalidCredentials() throws Exception {
        RegisterRequest registerRequest = new RegisterRequest(
                "Priya Nair",
                "priya@example.com",
                null,
                "StrongPassword99!",
                RoleName.DOCTOR
        );

        mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated());

        // Valid login
        LoginRequest validLogin = new LoginRequest("priya@example.com", "StrongPassword99!");
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validLogin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.data.user.roles[0]").value("DOCTOR"));

        // Invalid password
        LoginRequest wrongPassword = new LoginRequest("priya@example.com", "WrongPassword!");
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(wrongPassword)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("UNAUTHORIZED"));

        // Unknown email
        LoginRequest unknownEmail = new LoginRequest("nobody@example.com", "StrongPassword99!");
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(unknownEmail)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("UNAUTHORIZED"));
    }

    @Test
    void currentUserAndObjectLevelAuthorizationAreEnforced() throws Exception {
        String patientAToken = registerAndGetAccessToken("Patient A", "patient.a@example.com");
        String patientBToken = registerAndGetAccessToken("Patient B", "patient.b@example.com");

        UUID patientAId = userRepository.findByEmailIgnoreCase("patient.a@example.com").orElseThrow().getId();
        UUID patientBId = userRepository.findByEmailIgnoreCase("patient.b@example.com").orElseThrow().getId();

        // Unauthenticated request to /auth/me
        mockMvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized());

        // Authenticated /auth/me
        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + patientAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("patient.a@example.com"));

        // Object-level: Patient A accessing own ID -> 200 OK
        mockMvc.perform(get("/api/v1/users/" + patientAId)
                        .header("Authorization", "Bearer " + patientAToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(patientAId.toString()));

        // Object-level: Patient A accessing Patient B's ID -> 403 FORBIDDEN
        mockMvc.perform(get("/api/v1/users/" + patientBId)
                        .header("Authorization", "Bearer " + patientAToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("ACCESS_DENIED"));

        // Role enforcement: Patient A accessing admin endpoint -> 403 FORBIDDEN
        mockMvc.perform(get("/api/v1/admin/users")
                        .header("Authorization", "Bearer " + patientBToken))
                .andExpect(status().isForbidden());
    }

    @Test
    void platformAdminCanManageRolesAndSuspendAccounts() throws Exception {
        String patientToken = registerAndGetAccessToken("Target User", "target@example.com");
        User targetUser = userRepository.findByEmailIgnoreCase("target@example.com").orElseThrow();

        String adminToken = createPlatformAdminAndGetToken("admin@swasthyapath.org");

        // Admin lists users
        mockMvc.perform(get("/api/v1/admin/users")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").isArray());

        // Admin assigns CLINIC_ADMIN role
        UpdateUserRolesRequest rolesRequest = new UpdateUserRolesRequest(Set.of(RoleName.CLINIC_ADMIN));
        mockMvc.perform(put("/api/v1/admin/users/" + targetUser.getId() + "/roles")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rolesRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.roles[0]").value("CLINIC_ADMIN"));

        // Admin suspends target user
        UpdateAccountStatusRequest suspendRequest = new UpdateAccountStatusRequest(
                AccountStatus.SUSPENDED,
                "Policy violation"
        );
        mockMvc.perform(patch("/api/v1/admin/users/" + targetUser.getId() + "/status")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(suspendRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accountStatus").value("SUSPENDED"));

        // Suspended user's existing JWT is rejected on protected endpoint
        mockMvc.perform(get("/api/v1/auth/me")
                        .header("Authorization", "Bearer " + patientToken))
                .andExpect(status().isUnauthorized());

        // Suspended user cannot log in
        LoginRequest loginRequest = new LoginRequest("target@example.com", "SecurePass123!");
        mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("FORBIDDEN"));
    }

    @Test
    void refreshTokenRotationAndLogoutInvalidationWork() throws Exception {
        RegisterRequest registerRequest = new RegisterRequest(
                "Vikram Singh",
                "vikram@example.com",
                null,
                "SecurePass123!",
                null
        );

        MvcResult regResult = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(registerRequest)))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode regJson = objectMapper.readTree(regResult.getResponse().getContentAsString());
        String accessToken = regJson.get("data").get("accessToken").asText();
        String refreshToken1 = regJson.get("data").get("refreshToken").asText();

        // Refresh token rotates token1 -> token2
        MvcResult refreshResult = mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RefreshTokenRequest(refreshToken1))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.refreshToken").isNotEmpty())
                .andReturn();

        String refreshToken2 = objectMapper.readTree(refreshResult.getResponse().getContentAsString())
                .get("data").get("refreshToken").asText();
        assertThat(refreshToken2).isNotEqualTo(refreshToken1);

        // Old rotated token1 is rejected
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RefreshTokenRequest(refreshToken1))))
                .andExpect(status().isUnauthorized());

        // Logout invalidates refreshToken2
        mockMvc.perform(post("/api/v1/auth/logout")
                        .header("Authorization", "Bearer " + accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LogoutRequest(refreshToken2))))
                .andExpect(status().isOk());

        // refreshToken2 is now rejected
        mockMvc.perform(post("/api/v1/auth/refresh")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RefreshTokenRequest(refreshToken2))))
                .andExpect(status().isUnauthorized());
    }

    private String registerAndGetAccessToken(String name, String email) throws Exception {
        RegisterRequest request = new RegisterRequest(name, email, null, "SecurePass123!", null);
        MvcResult result = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("data").get("accessToken").asText();
    }

    private String createPlatformAdminAndGetToken(String email) throws Exception {
        Role adminRole = roleRepository.findByName(RoleName.PLATFORM_ADMIN).orElseThrow();
        User admin = new User();
        admin.setFullName("Platform Admin");
        admin.setEmail(email);
        admin.setPasswordHash(passwordEncoder.encode("AdminPass123!"));
        admin.setAccountStatus(AccountStatus.ACTIVE);
        admin.setRoles(Set.of(adminRole));
        userRepository.save(admin);

        MvcResult result = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(email, "AdminPass123!"))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString())
                .get("data").get("accessToken").asText();
    }
}
