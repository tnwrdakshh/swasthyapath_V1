package com.swasthyapath.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swasthyapath.ai.client.AiServiceClient;
import com.swasthyapath.ai.client.ExternalAiContracts;
import com.swasthyapath.ai.config.AiServiceProperties;
import com.swasthyapath.ai.dto.AiPlatformHelpRequest;
import com.swasthyapath.ai.dto.AiSearchAssistRequest;
import com.swasthyapath.ai.dto.AiSpecialtyExplainRequest;
import com.swasthyapath.ai.safety.AiSafetyValidator;
import com.swasthyapath.identity.dto.AuthResponse;
import com.swasthyapath.identity.dto.LoginRequest;
import com.swasthyapath.identity.dto.RegisterRequest;
import com.swasthyapath.identity.entity.AccountStatus;
import com.swasthyapath.identity.entity.Role;
import com.swasthyapath.identity.entity.RoleName;
import com.swasthyapath.identity.entity.User;
import com.swasthyapath.identity.repository.RoleRepository;
import com.swasthyapath.identity.repository.UserRepository;
import com.swasthyapath.provider.dto.ProviderProfileRequest;
import com.swasthyapath.provider.dto.ProviderProfileResponse;
import com.swasthyapath.provider.dto.SpecialtyResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class AiIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AiServiceProperties aiServiceProperties;

    @Autowired
    private AiSafetyValidator safetyValidator;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private AiServiceClient aiServiceClient;

    private String verifiedDoctorName = "Dr. Siddharth Rao";

    @BeforeEach
    void setUp() throws Exception {
        aiServiceProperties.setEnabled(false);

        Role adminRole = roleRepository.findByName(RoleName.PLATFORM_ADMIN).orElseThrow();
        if (userRepository.findByEmailIgnoreCase("admin@swasthyapath.org").isEmpty()) {
            User admin = new User();
            admin.setEmail("admin@swasthyapath.org");
            admin.setFullName("Platform Admin");
            admin.setPasswordHash(passwordEncoder.encode("Admin@123456"));
            admin.setAccountStatus(AccountStatus.ACTIVE);
            admin.getRoles().add(adminRole);
            userRepository.save(admin);
        }

        MvcResult adminRes = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("admin@swasthyapath.org", "Admin@123456"))))
                .andExpect(status().isOk())
                .andReturn();
        String adminToken = objectMapper.readValue(
                objectMapper.readTree(adminRes.getResponse().getContentAsString()).get("data").toString(),
                AuthResponse.class
        ).accessToken();

        String uid = UUID.randomUUID().toString().substring(0, 8);
        long rand = System.currentTimeMillis() % 100000000L;

        MvcResult docRes = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RegisterRequest(
                                verifiedDoctorName,
                                "dr.sid." + uid + "@swasthyapath.org",
                                "+9155" + String.format("%08d", rand),
                                "DoctorPass@123",
                                RoleName.DOCTOR
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        String doctorToken = objectMapper.readValue(
                objectMapper.readTree(docRes.getResponse().getContentAsString()).get("data").toString(),
                AuthResponse.class
        ).accessToken();

        MvcResult specRes = mockMvc.perform(get("/api/v1/specialties/slug/cardiology"))
                .andExpect(status().isOk())
                .andReturn();
        SpecialtyResponse cardSpec = objectMapper.readValue(
                objectMapper.readTree(specRes.getResponse().getContentAsString()).get("data").toString(),
                SpecialtyResponse.class
        );

        MvcResult profRes = mockMvc.perform(post("/api/v1/providers/me")
                        .header("Authorization", "Bearer " + doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProviderProfileRequest(
                                verifiedDoctorName,
                                "Cardiologist",
                                9,
                                "Heart and vascular care",
                                "English",
                                Set.of(cardSpec.id()),
                                null,
                                null,
                                null
                        ))))
                .andExpect(status().isCreated())
                .andReturn();
        ProviderProfileResponse prof = objectMapper.readValue(
                objectMapper.readTree(profRes.getResponse().getContentAsString()).get("data").toString(),
                ProviderProfileResponse.class
        );

        mockMvc.perform(patchStatus(prof.id(), adminToken))
                .andExpect(status().isOk());
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder patchStatus(UUID id, String adminToken) {
        return org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                .patch("/api/v1/providers/" + id + "/verification")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\": \"VERIFIED\", \"verificationNotes\": \"Verified\"}");
    }

    @Test
    @DisplayName("Missing AI credentials: status reports fallbackMode=true and search still returns verified backend providers")
    void testMissingCredentialsGracefulFallback() throws Exception {
        mockMvc.perform(get("/api/v1/ai/status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.enabled").value(false))
                .andExpect(jsonPath("$.data.fallbackMode").value(true));

        mockMvc.perform(post("/api/v1/ai/search-assist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AiSearchAssistRequest("cardiology", null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.aiGenerated").value(false))
                .andExpect(jsonPath("$.data.aiStatus").value("DISABLED_BACKEND_FALLBACK"))
                .andExpect(jsonPath("$.data.providers", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$.data.providers[0].verificationStatus").value("VERIFIED"));
    }

    @Test
    @DisplayName("Emergency keywords trigger reviewed emergency guidance without calling AI")
    void testEmergencyGuidanceTrigger() throws Exception {
        mockMvc.perform(post("/api/v1/ai/search-assist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AiSearchAssistRequest("severe chest pain and difficulty breathing", null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.emergencyDetected").value(true))
                .andExpect(jsonPath("$.data.emergencyGuidance").value(containsString("112")));
    }

    @Test
    @DisplayName("Valid AI structured response grounds results in verified backend records")
    void testValidAiSearchGroundedInBackendRecords() throws Exception {
        aiServiceProperties.setEnabled(true);
        when(aiServiceClient.isAvailable()).thenReturn(true);
        when(aiServiceClient.structureSearch(any())).thenReturn(Optional.of(
                new ExternalAiContracts.SearchStructureResponse(
                        "cardiology",
                        null,
                        null,
                        "Matched your query to Cardiology.",
                        "AI-generated navigation assistance only."
                )
        ));

        mockMvc.perform(post("/api/v1/ai/search-assist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AiSearchAssistRequest("heart specialist", null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.aiGenerated").value(true))
                .andExpect(jsonPath("$.data.aiStatus").value("AI_ASSISTED"))
                .andExpect(jsonPath("$.data.appliedFilters.specialtySlug").value("cardiology"))
                .andExpect(jsonPath("$.data.providers", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    @DisplayName("Invalid AI response (fabricated specialty or diagnostic claim) is rejected by backend safety validator")
    void testInvalidAiResponseRejected() throws Exception {
        aiServiceProperties.setEnabled(true);
        when(aiServiceClient.structureSearch(any())).thenReturn(Optional.of(
                new ExternalAiContracts.SearchStructureResponse(
                        "invented-specialty-xyz",
                        null,
                        null,
                        "You have hypertension and should take 50mg medication.",
                        "Disclaimer"
                )
        ));

        mockMvc.perform(post("/api/v1/ai/search-assist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AiSearchAssistRequest("cardiology", null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.aiGenerated").value(false))
                .andExpect(jsonPath("$.data.aiStatus").value("INVALID_AI_RESPONSE_FALLBACK"));
    }

    @Test
    @DisplayName("AI service failure falls back cleanly without 500 error")
    void testAiServiceFailureFallback() throws Exception {
        aiServiceProperties.setEnabled(true);
        when(aiServiceClient.structureSearch(any())).thenReturn(Optional.empty());

        mockMvc.perform(post("/api/v1/ai/search-assist")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AiSearchAssistRequest("cardiology", null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.aiStatus").value("AI_UNAVAILABLE_FALLBACK"))
                .andExpect(jsonPath("$.data.providers", hasSize(greaterThanOrEqualTo(1))));
    }

    @Test
    @DisplayName("Data minimization strips PII and specialty explanation/platform help endpoints respond")
    void testDataMinimizationAndHelpEndpoints() throws Exception {
        String sanitized = safetyValidator.sanitizeForExternalAi(
                "Find heart doctor for patient@example.com or +919876543210");
        assertThat(sanitized).doesNotContain("patient@example.com");
        assertThat(sanitized).doesNotContain("9876543210");
        assertThat(sanitized).contains("[EMAIL_REDACTED]");
        assertThat(sanitized).contains("[PHONE_REDACTED]");

        aiServiceProperties.setEnabled(true);
        when(aiServiceClient.explainSpecialty(any())).thenReturn(Optional.of(
                new ExternalAiContracts.SpecialtyExplainResponse(
                        "Cardiology covers heart and blood vessel conditions.",
                        List.of("Routine heart checkup"),
                        "AI-generated educational summary."
                )
        ));

        mockMvc.perform(post("/api/v1/ai/explain-specialty")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AiSpecialtyExplainRequest("cardiology"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.specialtySlug").value("cardiology"))
                .andExpect(jsonPath("$.data.aiGenerated").value(true));

        mockMvc.perform(post("/api/v1/ai/platform-help")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AiPlatformHelpRequest("How do I cancel an appointment?"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.topic").value("Cancelling an Appointment"))
                .andExpect(jsonPath("$.data.guidanceSteps", hasSize(greaterThanOrEqualTo(2))));
    }
}
