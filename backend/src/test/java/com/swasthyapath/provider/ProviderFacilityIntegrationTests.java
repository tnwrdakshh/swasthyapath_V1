package com.swasthyapath.provider;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swasthyapath.clinic.dto.FacilityRequest;
import com.swasthyapath.clinic.dto.FacilityResponse;
import com.swasthyapath.clinic.entity.FacilityType;
import com.swasthyapath.identity.dto.AuthResponse;
import com.swasthyapath.identity.dto.LoginRequest;
import com.swasthyapath.identity.dto.RegisterRequest;
import com.swasthyapath.identity.entity.RoleName;
import com.swasthyapath.provider.dto.*;
import com.swasthyapath.identity.entity.AccountStatus;
import com.swasthyapath.identity.entity.Role;
import com.swasthyapath.identity.entity.User;
import com.swasthyapath.identity.repository.RoleRepository;
import com.swasthyapath.identity.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class ProviderFacilityIntegrationTests {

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

    private String adminToken;
    private String doctorToken;
    private String patientToken;

    @BeforeEach
    void setUp() throws Exception {
        // Ensure admin user exists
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

        // Authenticate Platform Admin
        LoginRequest adminLogin = new LoginRequest("admin@swasthyapath.org", "Admin@123456");
        MvcResult adminResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(adminLogin)))
                .andExpect(status().isOk())
                .andReturn();
        AuthResponse adminAuth = objectMapper.readValue(
                objectMapper.readTree(adminResult.getResponse().getContentAsString()).get("data").toString(),
                AuthResponse.class
        );
        this.adminToken = adminAuth.accessToken();

        // Register a DOCTOR user
        String uniqueId = UUID.randomUUID().toString().substring(0, 8);
        long randNum = System.currentTimeMillis() % 100000000L;
        RegisterRequest doctorRegister = new RegisterRequest(
                "Dr. Aarav Sharma",
                "dr." + uniqueId + "@hospital.org",
                "+9198" + String.format("%08d", randNum),
                "DoctorPass@123",
                RoleName.DOCTOR
        );
        MvcResult doctorResult = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(doctorRegister)))
                .andExpect(status().isCreated())
                .andReturn();
        AuthResponse doctorAuth = objectMapper.readValue(
                objectMapper.readTree(doctorResult.getResponse().getContentAsString()).get("data").toString(),
                AuthResponse.class
        );
        this.doctorToken = doctorAuth.accessToken();

        // Register a regular PATIENT user
        RegisterRequest patientRegister = new RegisterRequest(
                "Rohan Verma",
                "patient." + uniqueId + "@gmail.com",
                "+9199" + String.format("%08d", randNum),
                "PatientPass@123",
                RoleName.PATIENT
        );
        MvcResult patientResult = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patientRegister)))
                .andExpect(status().isCreated())
                .andReturn();
        AuthResponse patientAuth = objectMapper.readValue(
                objectMapper.readTree(patientResult.getResponse().getContentAsString()).get("data").toString(),
                AuthResponse.class
        );
        this.patientToken = patientAuth.accessToken();
    }

    @Test
    @DisplayName("Specialties seeded by Flyway migration can be listed and retrieved")
    void testSpecialtiesListingAndRetrieval() throws Exception {
        mockMvc.perform(get("/api/v1/specialties"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(12))))
                .andExpect(jsonPath("$.data[?(@.slug == 'cardiology')].name").value("Cardiology"));

        mockMvc.perform(get("/api/v1/specialties/slug/cardiology"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.slug").value("cardiology"))
                .andExpect(jsonPath("$.data.name").value("Cardiology"));
    }

    @Test
    @DisplayName("Facility creation, admin verification, and public retrieval work correctly")
    void testFacilityLifecycleAndPermissions() throws Exception {
        // Patient cannot create facility (requires CLINIC_ADMIN, HOSPITAL_ADMIN, or PLATFORM_ADMIN)
        FacilityRequest facilityReq = new FacilityRequest(
                "Apollo Spectra Care",
                FacilityType.HOSPITAL,
                "123 Central Ave, Koramangala",
                "Bengaluru",
                "Karnataka",
                "560034",
                12.9352,
                77.6245,
                "+918022334455",
                "contact@apollospectra.org",
                "24x7 Emergency & Inpatient Care",
                "Wheelchair accessible"
        );

        mockMvc.perform(post("/api/v1/facilities")
                        .header("Authorization", "Bearer " + patientToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(facilityReq)))
                .andExpect(status().isForbidden());

        // Platform admin creates facility
        MvcResult createResult = mockMvc.perform(post("/api/v1/facilities")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(facilityReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.verificationStatus").value("PENDING"))
                .andReturn();

        FacilityResponse createdFacility = objectMapper.readValue(
                objectMapper.readTree(createResult.getResponse().getContentAsString()).get("data").toString(),
                FacilityResponse.class
        );

        // Public retrieval works
        mockMvc.perform(get("/api/v1/facilities/" + createdFacility.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Apollo Spectra Care"));

        // Admin verifies facility
        mockMvc.perform(patch("/api/v1/facilities/" + createdFacility.id() + "/verification")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"verificationStatus\": \"VERIFIED\", \"notes\": \"License checked with state council\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.verificationStatus").value("VERIFIED"));
    }

    @Test
    @DisplayName("Provider profile lifecycle: creation, update, verification enforcement, and search")
    void testProviderProfileAndVerificationLifecycle() throws Exception {
        // Step 1: Create a verified facility for association
        FacilityRequest facilityReq = new FacilityRequest(
                "City Health Center",
                FacilityType.CLINIC,
                "7th Main, Indiranagar",
                "Bengaluru",
                "Karnataka",
                "560038",
                12.9716,
                77.6412,
                "+918099887766",
                "info@cityhealth.org",
                "Mon-Sat 9AM-8PM",
                "Ramp access available"
        );
        MvcResult facilityResult = mockMvc.perform(post("/api/v1/facilities")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(facilityReq)))
                .andExpect(status().isCreated())
                .andReturn();
        FacilityResponse facility = objectMapper.readValue(
                objectMapper.readTree(facilityResult.getResponse().getContentAsString()).get("data").toString(),
                FacilityResponse.class
        );

        // Fetch Cardiology specialty id
        MvcResult specialtyResult = mockMvc.perform(get("/api/v1/specialties/slug/cardiology"))
                .andExpect(status().isOk())
                .andReturn();
        SpecialtyResponse cardSpecialty = objectMapper.readValue(
                objectMapper.readTree(specialtyResult.getResponse().getContentAsString()).get("data").toString(),
                SpecialtyResponse.class
        );

        // Step 2: Doctor creates provider profile
        ProviderProfileRequest profileReq = new ProviderProfileRequest(
                "Dr. Aarav Sharma",
                "Consultant Cardiologist",
                12,
                "Experienced cardiologist specialized in interventional procedures and preventative care.",
                "English, Hindi, Kannada",
                Set.of(cardSpecialty.id()),
                List.of(new QualificationDto("MBBS, MD (Cardiology)", "All India Institute of Medical Sciences", 2012)),
                new ProfessionalRegistrationDto("KMC-2012-98765", "Karnataka Medical Council", 2012, LocalDate.of(2030, 12, 31)),
                List.of(new ProviderFacilityDto(facility.id(), facility.name(), "VISITING_CONSULTANT", BigDecimal.valueOf(800.00), "INR", true))
        );

        MvcResult profileCreateResult = mockMvc.perform(post("/api/v1/providers/me")
                        .header("Authorization", "Bearer " + doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(profileReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.verificationStatus").value("PENDING"))
                .andExpect(jsonPath("$.data.professionalName").value("Dr. Aarav Sharma"))
                .andExpect(jsonPath("$.data.yearsOfExperience").value(12))
                .andExpect(jsonPath("$.data.specialties", hasSize(1)))
                .andExpect(jsonPath("$.data.qualifications", hasSize(1)))
                .andExpect(jsonPath("$.data.facilityAssociations", hasSize(1)))
                .andReturn();

        ProviderProfileResponse createdProfile = objectMapper.readValue(
                objectMapper.readTree(profileCreateResult.getResponse().getContentAsString()).get("data").toString(),
                ProviderProfileResponse.class
        );

        // Step 3: Doctor cannot self-verify (403 Forbidden for non-PLATFORM_ADMIN)
        mockMvc.perform(patch("/api/v1/providers/" + createdProfile.id() + "/verification")
                        .header("Authorization", "Bearer " + doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"VERIFIED\", \"verificationNotes\": \"Self approval\"}"))
                .andExpect(status().isForbidden());

        // Step 4: Admin verifies provider
        mockMvc.perform(patch("/api/v1/providers/" + createdProfile.id() + "/verification")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"VERIFIED\", \"verificationNotes\": \"KMC registration validated successfully\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.verificationStatus").value("VERIFIED"))
                .andExpect(jsonPath("$.data.verificationNotes").value("KMC registration validated successfully"));

        // Step 5: Discovery search filtering
        // Search by query
        mockMvc.perform(get("/api/v1/discovery/providers?query=Aarav"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].professionalName").value("Dr. Aarav Sharma"));

        // Search by specialty slug
        mockMvc.perform(get("/api/v1/discovery/providers?specialtySlug=cardiology"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(greaterThanOrEqualTo(1))));

        // Search by city location
        mockMvc.perform(get("/api/v1/discovery/providers?city=Bengaluru"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(greaterThanOrEqualTo(1))));

        // Search by verification status
        mockMvc.perform(get("/api/v1/discovery/providers?verificationStatus=VERIFIED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(greaterThanOrEqualTo(1))));

        // Search by non-matching city yields 0 results
        mockMvc.perform(get("/api/v1/discovery/providers?city=NonExistentCityXYZ"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(0)));
    }

    @Test
    @DisplayName("Invalid requests fail validation gracefully")
    void testInvalidProviderProfileRequest() throws Exception {
        // Missing required professional name & title
        String invalidPayload = "{\"yearsOfExperience\": -5}";
        mockMvc.perform(post("/api/v1/providers/me")
                        .header("Authorization", "Bearer " + doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors", notNullValue()));
    }
}
