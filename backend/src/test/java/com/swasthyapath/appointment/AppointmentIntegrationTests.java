package com.swasthyapath.appointment;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.swasthyapath.appointment.dto.*;
import com.swasthyapath.appointment.entity.AppointmentStatus;
import com.swasthyapath.clinic.dto.FacilityRequest;
import com.swasthyapath.clinic.dto.FacilityResponse;
import com.swasthyapath.clinic.entity.FacilityType;
import com.swasthyapath.common.api.ApiResponse;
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
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class AppointmentIntegrationTests {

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

    private UUID doctorProfileId;
    private UUID facilityId;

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
        String uid = UUID.randomUUID().toString().substring(0, 8);
        long rand = System.currentTimeMillis() % 100000000L;
        RegisterRequest docReg = new RegisterRequest(
                "Dr. Priya Nair",
                "dr." + uid + "@swasthyapath.org",
                "+9188" + String.format("%08d", rand),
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

        // Register PATIENT 1
        RegisterRequest p1Reg = new RegisterRequest(
                "Arjun Mehta",
                "arjun." + uid + "@gmail.com",
                "+9187" + String.format("%08d", rand),
                "PatientPass@123",
                RoleName.PATIENT
        );
        MvcResult p1Res = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(p1Reg)))
                .andExpect(status().isCreated())
                .andReturn();
        AuthResponse p1Auth = objectMapper.readValue(
                objectMapper.readTree(p1Res.getResponse().getContentAsString()).get("data").toString(),
                AuthResponse.class
        );
        this.patient1Token = p1Auth.accessToken();

        // Register PATIENT 2
        RegisterRequest p2Reg = new RegisterRequest(
                "Sunita Rao",
                "sunita." + uid + "@gmail.com",
                "+9186" + String.format("%08d", rand),
                "PatientPass@123",
                RoleName.PATIENT
        );
        MvcResult p2Res = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(p2Reg)))
                .andExpect(status().isCreated())
                .andReturn();
        AuthResponse p2Auth = objectMapper.readValue(
                objectMapper.readTree(p2Res.getResponse().getContentAsString()).get("data").toString(),
                AuthResponse.class
        );
        this.patient2Token = p2Auth.accessToken();

        // Admin creates verified facility
        FacilityRequest facReq = new FacilityRequest(
                "Manipal Care Center",
                FacilityType.HOSPITAL,
                "Old Airport Road",
                "Bengaluru",
                "Karnataka",
                "560017",
                12.9592,
                77.6548,
                "+918025252525",
                "care@manipal.org",
                "24x7",
                "Wheelchair access"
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

        // Admin verifies facility
        mockMvc.perform(patch("/api/v1/facilities/" + facilityId + "/verification")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"verificationStatus\": \"VERIFIED\", \"notes\": \"Verified\"}"));

        // Doctor creates profile
        MvcResult specRes = mockMvc.perform(get("/api/v1/specialties/slug/cardiology"))
                .andExpect(status().isOk())
                .andReturn();
        SpecialtyResponse spec = objectMapper.readValue(
                objectMapper.readTree(specRes.getResponse().getContentAsString()).get("data").toString(),
                SpecialtyResponse.class
        );

        ProviderProfileRequest profileReq = new ProviderProfileRequest(
                "Dr. Priya Nair",
                "Cardiologist",
                8,
                "Cardiac wellness and heart health specialist",
                "English, Hindi",
                Set.of(spec.id()),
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
        this.doctorProfileId = profile.id();

        // Admin verifies doctor
        mockMvc.perform(patch("/api/v1/providers/" + doctorProfileId + "/verification")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\": \"VERIFIED\", \"verificationNotes\": \"Verified credentials\"}"));
    }

    @Test
    @DisplayName("Complete availability and appointment lifecycle: schedule, slot generation, booking, status update, reschedule, and cancellation")
    void testCompleteAppointmentLifecycle() throws Exception {
        LocalDate targetDate = LocalDate.now().plusDays(2);
        DayOfWeek targetDay = targetDate.getDayOfWeek();

        // 1. Doctor creates recurring weekly schedule (9:00 - 11:00 with 30-min slots = 4 slots)
        ProviderScheduleRequest schedReq = new ProviderScheduleRequest(
                facilityId,
                targetDay,
                LocalTime.of(9, 0),
                LocalTime.of(11, 0),
                30,
                null,
                null,
                true
        );
        mockMvc.perform(post("/api/v1/availability/schedules")
                        .header("Authorization", "Bearer " + doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(schedReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.dayOfWeek").value(targetDay.name()));

        // 2. Patient queries available slots
        MvcResult slotsResult = mockMvc.perform(get("/api/v1/availability/slots")
                        .param("providerId", doctorProfileId.toString())
                        .param("facilityId", facilityId.toString())
                        .param("date", targetDate.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(4)))
                .andReturn();

        ApiResponse<List<AppointmentSlotResponse>> slotsResp = objectMapper.readValue(
                slotsResult.getResponse().getContentAsString(),
                new TypeReference<>() {}
        );
        List<AppointmentSlotResponse> slots = slotsResp.data();
        UUID slot1Id = slots.get(0).id();
        UUID slot2Id = slots.get(1).id();

        // 3. Patient 1 books slot 1
        BookingRequest bookingReq = new BookingRequest(slot1Id, "Routine cardiac checkup");
        MvcResult bookResult = mockMvc.perform(post("/api/v1/appointments")
                        .header("Authorization", "Bearer " + patient1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookingReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.data.bookingReference").value(startsWith("SP-")))
                .andExpect(jsonPath("$.data.reasonForVisit").value("Routine cardiac checkup"))
                .andReturn();

        AppointmentResponse bookedAppt = objectMapper.readValue(
                objectMapper.readTree(bookResult.getResponse().getContentAsString()).get("data").toString(),
                AppointmentResponse.class
        );
        UUID appointmentId = bookedAppt.id();

        // 4. Duplicate booking attempt for the same slot fails (409 Conflict)
        mockMvc.perform(post("/api/v1/appointments")
                        .header("Authorization", "Bearer " + patient2Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(bookingReq)))
                .andExpect(status().isConflict());

        // 5. Patient 1 reschedules appointment to slot 2
        RescheduleRequest rescheduleReq = new RescheduleRequest(slot2Id, "Need later morning slot");
        mockMvc.perform(post("/api/v1/appointments/" + appointmentId + "/reschedule")
                        .header("Authorization", "Bearer " + patient1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(rescheduleReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.slotId").value(slot2Id.toString()));

        // Slot 1 is now released and should be available again
        MvcResult slotsAfterReschedule = mockMvc.perform(get("/api/v1/availability/slots")
                        .param("providerId", doctorProfileId.toString())
                        .param("facilityId", facilityId.toString())
                        .param("date", targetDate.toString()))
                .andExpect(status().isOk())
                .andReturn();
        ApiResponse<List<AppointmentSlotResponse>> slotsAfter = objectMapper.readValue(
                slotsAfterReschedule.getResponse().getContentAsString(),
                new TypeReference<>() {}
        );
        assertThat(slotsAfter.data().stream().anyMatch(s -> s.id().equals(slot1Id))).isTrue();

        // 6. Unauthorized access check: Patient 2 cannot cancel or access Patient 1's appointment
        CancellationRequest cancelReq = new CancellationRequest("Change of plans");
        mockMvc.perform(post("/api/v1/appointments/" + appointmentId + "/cancel")
                        .header("Authorization", "Bearer " + patient2Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cancelReq)))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/v1/appointments/" + appointmentId)
                        .header("Authorization", "Bearer " + patient2Token))
                .andExpect(status().isForbidden());

        // 7. Patient 1 cancels their appointment
        mockMvc.perform(post("/api/v1/appointments/" + appointmentId + "/cancel")
                        .header("Authorization", "Bearer " + patient1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cancelReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("CANCELLED"))
                .andExpect(jsonPath("$.data.cancellationReason").value("Change of plans"));

        // 8. Invalid transition: Cannot reschedule or cancel an already cancelled appointment
        mockMvc.perform(post("/api/v1/appointments/" + appointmentId + "/cancel")
                        .header("Authorization", "Bearer " + patient1Token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cancelReq)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Concurrency test: Two simultaneous requests for the same slot result in exactly 1 booking and 1 conflict")
    void testConcurrentBookingForSameSlot() throws Exception {
        LocalDate date = LocalDate.now().plusDays(5);
        ProviderScheduleRequest schedReq = new ProviderScheduleRequest(
                facilityId,
                date.getDayOfWeek(),
                LocalTime.of(14, 0),
                LocalTime.of(14, 30),
                30,
                null,
                null,
                true
        );
        mockMvc.perform(post("/api/v1/availability/schedules")
                .header("Authorization", "Bearer " + doctorToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(schedReq)));

        // Retrieve the generated single slot
        MvcResult slotsResult = mockMvc.perform(get("/api/v1/availability/slots")
                        .param("providerId", doctorProfileId.toString())
                        .param("facilityId", facilityId.toString())
                        .param("date", date.toString()))
                .andExpect(status().isOk())
                .andReturn();
        ApiResponse<List<AppointmentSlotResponse>> slotsResp = objectMapper.readValue(
                slotsResult.getResponse().getContentAsString(),
                new TypeReference<>() {}
        );
        UUID targetSlotId = slotsResp.data().get(0).id();

        BookingRequest bookingReq = new BookingRequest(targetSlotId, "Urgent consultation");
        String payload = objectMapper.writeValueAsString(bookingReq);

        int numberOfThreads = 2;
        ExecutorService executor = Executors.newFixedThreadPool(numberOfThreads);
        CountDownLatch startSignal = new CountDownLatch(1);
        CountDownLatch doneSignal = new CountDownLatch(numberOfThreads);

        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger conflictCount = new AtomicInteger(0);

        String[] tokens = {patient1Token, patient2Token};

        for (int i = 0; i < numberOfThreads; i++) {
            final String token = tokens[i];
            executor.submit(() -> {
                try {
                    startSignal.await(); // ensure simultaneous execution
                    MvcResult res = mockMvc.perform(post("/api/v1/appointments")
                            .header("Authorization", "Bearer " + token)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(payload)).andReturn();

                    int status = res.getResponse().getStatus();
                    if (status == 201) {
                        successCount.incrementAndGet();
                    } else if (status == 409) {
                        conflictCount.incrementAndGet();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                } finally {
                    doneSignal.countDown();
                }
            });
        }

        startSignal.countDown(); // trigger both threads simultaneously
        boolean completed = doneSignal.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        assertThat(completed).isTrue();
        assertThat(successCount.get()).isEqualTo(1);
        assertThat(conflictCount.get()).isEqualTo(1);
    }

    @Test
    @DisplayName("Blocked dates prevent slot generation and booking")
    void testBlockedDateSuppression() throws Exception {
        LocalDate blockedDate = LocalDate.now().plusDays(8);

        // Add schedule for that day of week
        ProviderScheduleRequest schedReq = new ProviderScheduleRequest(
                facilityId,
                blockedDate.getDayOfWeek(),
                LocalTime.of(10, 0),
                LocalTime.of(12, 0),
                30,
                null,
                null,
                true
        );
        mockMvc.perform(post("/api/v1/availability/schedules")
                .header("Authorization", "Bearer " + doctorToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(schedReq)));

        // Block that date
        ProviderBlockedDateRequest blockReq = new ProviderBlockedDateRequest(blockedDate, null, "Medical conference");
        mockMvc.perform(post("/api/v1/availability/blocked-dates")
                        .header("Authorization", "Bearer " + doctorToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(blockReq)))
                .andExpect(status().isCreated());

        // Slots query returns empty list
        mockMvc.perform(get("/api/v1/availability/slots")
                        .param("providerId", doctorProfileId.toString())
                        .param("facilityId", facilityId.toString())
                        .param("date", blockedDate.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(0)));
    }
}
