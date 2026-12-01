package com.swasthyapath.clinic;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.swasthyapath.appointment.dto.ProviderScheduleRequest;
import com.swasthyapath.clinic.dto.FacilityProviderAssociationRequest;
import com.swasthyapath.clinic.dto.FacilityRequest;
import com.swasthyapath.clinic.dto.FacilityResponse;
import com.swasthyapath.clinic.entity.FacilityType;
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
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class FacilityAdminAuthorizationIntegrationTests {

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

    private String clinicAdmin1Token;
    private String clinicAdmin2Token;
    private String doctorToken;
    private UUID providerId;

    @BeforeEach
    void setUp() throws Exception {
        String uid = UUID.randomUUID().toString().substring(0, 8);
        long rand = System.currentTimeMillis() % 100000000L;

        Role clinicAdminRole = roleRepository.findByName(RoleName.CLINIC_ADMIN).orElseThrow();

        // Create Clinic Admin 1
        String admin1Email = "clinic1." + uid + "@swasthyapath.org";
        User admin1 = new User();
        admin1.setEmail(admin1Email);
        admin1.setFullName("Clinic Admin One");
        admin1.setPasswordHash(passwordEncoder.encode("AdminPass@123"));
        admin1.setAccountStatus(AccountStatus.ACTIVE);
        admin1.getRoles().add(clinicAdminRole);
        userRepository.save(admin1);
        this.clinicAdmin1Token = login(admin1Email, "AdminPass@123");

        // Create Clinic Admin 2
        String admin2Email = "clinic2." + uid + "@swasthyapath.org";
        User admin2 = new User();
        admin2.setEmail(admin2Email);
        admin2.setFullName("Clinic Admin Two");
        admin2.setPasswordHash(passwordEncoder.encode("AdminPass@123"));
        admin2.setAccountStatus(AccountStatus.ACTIVE);
        admin2.getRoles().add(clinicAdminRole);
        userRepository.save(admin2);
        this.clinicAdmin2Token = login(admin2Email, "AdminPass@123");

        // Register Doctor and create profile
        RegisterRequest docReg = new RegisterRequest(
                "Dr. Meera Iyer",
                "dr.meera." + uid + "@swasthyapath.org",
                "+9177" + String.format("%08d", rand),
                "DoctorPass@123",
                RoleName.DOCTOR
        );
        MvcResult docRes = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(docReg)))
                .andExpect(status().isCreated())
                .andReturn();
        AuthResponse docAuth = objectMapper.readValue(
                objectMapper.readTree(docRes.getResponse().getContentAsString()).get("data").toString(),
                AuthResponse.class
        );
        this.doctorToken = docAuth.accessToken();

        ProviderProfileRequest profileReq = new ProviderProfileRequest(
                "Dr. Meera Iyer",
                "General Physician",
                6,
                "Primary care and preventive medicine.",
                "English, Tamil",
                null,
                null,
                null,
                null
        );
        MvcResult profileRes = mockMvc.perform(post("/api/v1/providers/me")
                        .header("Authorization", "Bearer " + doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(profileReq)))
                .andExpect(status().isCreated())
                .andReturn();
        ProviderProfileResponse profile = objectMapper.readValue(
                objectMapper.readTree(profileRes.getResponse().getContentAsString()).get("data").toString(),
                ProviderProfileResponse.class
        );
        this.providerId = profile.id();
    }

    private String login(String email, String password) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(email, password))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readValue(
                objectMapper.readTree(res.getResponse().getContentAsString()).get("data").toString(),
                AuthResponse.class
        ).accessToken();
    }

    @Test
    @DisplayName("Facility admin scope: permitted facility management succeeds; cross-facility access is forbidden")
    void testFacilityAdminScopingAndProviderAssociation() throws Exception {
        FacilityRequest facReq = new FacilityRequest(
                "Sunrise Community Clinic",
                FacilityType.CLINIC,
                "14 MG Road",
                "Bengaluru",
                "Karnataka",
                "560001",
                null,
                null,
                "+918012345678",
                "contact@sunriseclinic.org",
                "Mon-Sat 8AM-8PM",
                "Ground floor access"
        );

        MvcResult createRes = mockMvc.perform(post("/api/v1/facilities")
                        .header("Authorization", "Bearer " + clinicAdmin1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(facReq)))
                .andExpect(status().isCreated())
                .andReturn();

        FacilityResponse facility = objectMapper.readValue(
                objectMapper.readTree(createRes.getResponse().getContentAsString()).get("data").toString(),
                FacilityResponse.class
        );

        // Clinic Admin 1 sees their facility in /facilities/me; Clinic Admin 2 does not
        mockMvc.perform(get("/api/v1/facilities/me")
                        .header("Authorization", "Bearer " + clinicAdmin1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)));

        mockMvc.perform(get("/api/v1/facilities/me")
                        .header("Authorization", "Bearer " + clinicAdmin2Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(0)));

        // Clinic Admin 1 associates provider with their facility
        FacilityProviderAssociationRequest assocReq = new FacilityProviderAssociationRequest(
                providerId,
                "CONSULTANT",
                BigDecimal.valueOf(500),
                "INR",
                true
        );
        mockMvc.perform(post("/api/v1/facilities/" + facility.id() + "/providers")
                        .header("Authorization", "Bearer " + clinicAdmin1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(assocReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.providerId").value(providerId.toString()));

        // Clinic Admin 2 cannot associate or remove providers on Clinic Admin 1's facility
        mockMvc.perform(delete("/api/v1/facilities/" + facility.id() + "/providers/" + providerId)
                        .header("Authorization", "Bearer " + clinicAdmin2Token))
                .andExpect(status().isForbidden());

        // Clinic Admin 1 can create schedule for provider at their facility; Clinic Admin 2 cannot
        ProviderScheduleRequest schedReq = new ProviderScheduleRequest(
                facility.id(),
                DayOfWeek.MONDAY,
                LocalTime.of(9, 0),
                LocalTime.of(12, 0),
                30,
                null,
                null,
                true
        );
        mockMvc.perform(post("/api/v1/availability/schedules/facilities/" + facility.id() + "/providers/" + providerId)
                        .header("Authorization", "Bearer " + clinicAdmin1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(schedReq)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/availability/schedules/facilities/" + facility.id() + "/providers/" + providerId)
                        .header("Authorization", "Bearer " + clinicAdmin2Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(schedReq)))
                .andExpect(status().isForbidden());

        // Clinic Admin 1 can view facility appointments; Clinic Admin 2 cannot
        mockMvc.perform(get("/api/v1/appointments/facility/" + facility.id())
                        .header("Authorization", "Bearer " + clinicAdmin1Token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/appointments/facility/" + facility.id())
                        .header("Authorization", "Bearer " + clinicAdmin2Token))
                .andExpect(status().isForbidden());
    }
}
