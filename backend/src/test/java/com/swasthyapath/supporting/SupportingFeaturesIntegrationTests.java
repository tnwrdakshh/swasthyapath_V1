package com.swasthyapath.supporting;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.swasthyapath.appointment.dto.AppointmentResponse;
import com.swasthyapath.appointment.dto.AppointmentSlotResponse;
import com.swasthyapath.appointment.dto.BookingRequest;
import com.swasthyapath.appointment.dto.ProviderScheduleRequest;
import com.swasthyapath.clinic.dto.FacilityRequest;
import com.swasthyapath.clinic.dto.FacilityResponse;
import com.swasthyapath.clinic.entity.FacilityType;
import com.swasthyapath.common.api.ApiResponse;
import com.swasthyapath.document.dto.DocumentResponse;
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
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class SupportingFeaturesIntegrationTests {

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
    private String patient1Token;
    private String patient2Token;
    private UUID providerId;
    private UUID facilityId;

    @BeforeEach
    void setUp() throws Exception {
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
        this.adminToken = objectMapper.readValue(
                objectMapper.readTree(adminRes.getResponse().getContentAsString()).get("data").toString(),
                AuthResponse.class
        ).accessToken();

        String uid = UUID.randomUUID().toString().substring(0, 8);
        long rand = System.currentTimeMillis() % 100000000L;

        this.doctorToken = registerUser("Dr. Kavita Rao", "dr.kavita." + uid + "@swasthyapath.org",
                "+9166" + String.format("%08d", rand), RoleName.DOCTOR);
        this.patient1Token = registerUser("Ananya Sen", "ananya." + uid + "@gmail.com",
                "+9165" + String.format("%08d", rand), RoleName.PATIENT);
        this.patient2Token = registerUser("Vikram Joshi", "vikram." + uid + "@gmail.com",
                "+9164" + String.format("%08d", rand), RoleName.PATIENT);

        // Create & verify facility
        FacilityRequest facReq = new FacilityRequest(
                "District General Hospital",
                FacilityType.HOSPITAL,
                "45 Station Road",
                "Pune",
                "Maharashtra",
                "411001",
                18.5204,
                73.8567,
                "+912026123456",
                "info@dghpune.org",
                "24x7 OPD & Emergency",
                "Wheelchair accessible entrance"
        );
        MvcResult facRes = mockMvc.perform(post("/api/v1/facilities")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(facReq)))
                .andExpect(status().isCreated())
                .andReturn();
        FacilityResponse fac = objectMapper.readValue(
                objectMapper.readTree(facRes.getResponse().getContentAsString()).get("data").toString(),
                FacilityResponse.class
        );
        this.facilityId = fac.id();

        mockMvc.perform(patch("/api/v1/facilities/" + facilityId + "/verification")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"verificationStatus\": \"VERIFIED\", \"notes\": \"Verified\"}"))
                .andExpect(status().isOk());

        // Create & verify provider
        ProviderProfileRequest profReq = new ProviderProfileRequest(
                "Dr. Kavita Rao",
                "Senior Physician",
                10,
                "Internal medicine specialist.",
                "English, Marathi, Hindi",
                null,
                null,
                null,
                null
        );
        MvcResult profRes = mockMvc.perform(post("/api/v1/providers/me")
                        .header("Authorization", "Bearer " + doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(profReq)))
                .andExpect(status().isCreated())
                .andReturn();
        ProviderProfileResponse prof = objectMapper.readValue(
                objectMapper.readTree(profRes.getResponse().getContentAsString()).get("data").toString(),
                ProviderProfileResponse.class
        );
        this.providerId = prof.id();

        mockMvc.perform(patch("/api/v1/providers/" + providerId + "/verification")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\": \"VERIFIED\", \"verificationNotes\": \"Verified\"}"))
                .andExpect(status().isOk());
    }

    private String registerUser(String name, String email, String phone, RoleName role) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new RegisterRequest(name, email, phone, "SecurePass@123", role))))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readValue(
                objectMapper.readTree(res.getResponse().getContentAsString()).get("data").toString(),
                AuthResponse.class
        ).accessToken();
    }

    @Test
    @DisplayName("Document upload, ownership enforcement, download, and deletion")
    void testDocumentOwnershipAndAccessRestrictions() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "synthetic-cbc-report.pdf",
                "application/pdf",
                "%PDF-1.4 synthetic test content".getBytes(StandardCharsets.UTF_8)
        );

        MvcResult uploadRes = mockMvc.perform(multipart("/api/v1/documents")
                        .file(file)
                        .param("title", "Synthetic CBC Lab Report")
                        .param("category", "LAB_REPORT")
                        .param("notes", "Synthetic test document")
                        .header("Authorization", "Bearer " + patient1Token))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.title").value("Synthetic CBC Lab Report"))
                .andExpect(jsonPath("$.data.category").value("LAB_REPORT"))
                .andReturn();

        DocumentResponse uploaded = objectMapper.readValue(
                objectMapper.readTree(uploadRes.getResponse().getContentAsString()).get("data").toString(),
                DocumentResponse.class
        );

        // Patient 1 can list and download their document
        mockMvc.perform(get("/api/v1/documents")
                        .header("Authorization", "Bearer " + patient1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)));

        mockMvc.perform(get("/api/v1/documents/" + uploaded.id() + "/download")
                        .header("Authorization", "Bearer " + patient1Token))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("synthetic-cbc-report.pdf")));

        // Patient 2 cannot view metadata, download, or delete Patient 1's document
        mockMvc.perform(get("/api/v1/documents/" + uploaded.id())
                        .header("Authorization", "Bearer " + patient2Token))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/documents/" + uploaded.id() + "/download")
                        .header("Authorization", "Bearer " + patient2Token))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/v1/documents/" + uploaded.id())
                        .header("Authorization", "Bearer " + patient2Token))
                .andExpect(status().isForbidden());

        // Unauthenticated access is blocked
        mockMvc.perform(get("/api/v1/documents/" + uploaded.id() + "/download"))
                .andExpect(status().isUnauthorized());

        // Patient 1 deletes document per retention policy
        mockMvc.perform(delete("/api/v1/documents/" + uploaded.id())
                        .header("Authorization", "Bearer " + patient1Token))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/documents/" + uploaded.id())
                        .header("Authorization", "Bearer " + patient1Token))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Notifications created on booking, read-state updates, and journey information retrieval")
    void testNotificationsAndJourneyInfo() throws Exception {
        LocalDate date = LocalDate.now().plusDays(3);
        ProviderScheduleRequest schedReq = new ProviderScheduleRequest(
                facilityId,
                date.getDayOfWeek(),
                LocalTime.of(10, 0),
                LocalTime.of(10, 30),
                30,
                null,
                null,
                true
        );
        mockMvc.perform(post("/api/v1/availability/schedules")
                        .header("Authorization", "Bearer " + doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(schedReq)))
                .andExpect(status().isCreated());

        MvcResult slotsRes = mockMvc.perform(get("/api/v1/availability/slots")
                        .param("providerId", providerId.toString())
                        .param("facilityId", facilityId.toString())
                        .param("date", date.toString()))
                .andExpect(status().isOk())
                .andReturn();
        ApiResponse<List<AppointmentSlotResponse>> slots = objectMapper.readValue(
                slotsRes.getResponse().getContentAsString(),
                new TypeReference<>() {}
        );
        UUID slotId = slots.data().get(0).id();

        MvcResult bookRes = mockMvc.perform(post("/api/v1/appointments")
                        .header("Authorization", "Bearer " + patient1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new BookingRequest(slotId, "General checkup"))))
                .andExpect(status().isCreated())
                .andReturn();
        AppointmentResponse appt = objectMapper.readValue(
                objectMapper.readTree(bookRes.getResponse().getContentAsString()).get("data").toString(),
                AppointmentResponse.class
        );

        // Patient 1 has 1 unread in-app notification with RECORDED status
        mockMvc.perform(get("/api/v1/notifications/unread-count")
                        .header("Authorization", "Bearer " + patient1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.unreadCount").value(1));

        MvcResult notifListRes = mockMvc.perform(get("/api/v1/notifications")
                        .header("Authorization", "Bearer " + patient1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content", hasSize(1)))
                .andExpect(jsonPath("$.data.content[0].deliveryStatus").value("RECORDED"))
                .andExpect(jsonPath("$.data.content[0].read").value(false))
                .andReturn();

        String notifId = objectMapper.readTree(notifListRes.getResponse().getContentAsString())
                .get("data").get("content").get(0).get("id").asText();

        // Patient 2 cannot mark Patient 1's notification as read
        mockMvc.perform(post("/api/v1/notifications/" + notifId + "/read")
                        .header("Authorization", "Bearer " + patient2Token))
                .andExpect(status().isForbidden());

        // Patient 1 marks notification as read
        mockMvc.perform(post("/api/v1/notifications/" + notifId + "/read")
                        .header("Authorization", "Bearer " + patient1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.read").value(true));

        // Journey info: public facility info
        mockMvc.perform(get("/api/v1/journey/facilities/" + facilityId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.facilityName").value("District General Hospital"))
                .andExpect(jsonPath("$.data.googleMapsUrl").value(containsString("18.5204,73.8567")))
                .andExpect(jsonPath("$.data.openStreetMapUrl").value(containsString("openstreetmap.org")))
                .andExpect(jsonPath("$.data.disclaimer").isNotEmpty());

        // Journey info: appointment-specific (Patient 1 allowed, Patient 2 forbidden)
        mockMvc.perform(get("/api/v1/journey/appointments/" + appt.id())
                        .header("Authorization", "Bearer " + patient1Token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.bookingReference").value(appt.bookingReference()));

        mockMvc.perform(get("/api/v1/journey/appointments/" + appt.id())
                        .header("Authorization", "Bearer " + patient2Token))
                .andExpect(status().isForbidden());
    }
}
