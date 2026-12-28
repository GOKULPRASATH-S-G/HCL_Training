package com.petportal.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.petportal.config.SecurityConfig;
import com.petportal.dto.ClinicDtos.AppointmentResponse;
import com.petportal.dto.ClinicDtos.BookAppointmentRequest;
import com.petportal.dto.ClinicDtos.RecordVisitRequest;
import com.petportal.dto.ClinicDtos.VisitResponse;
import com.petportal.model.Role;
import com.petportal.security.JwtAuthenticationFilter;
import com.petportal.security.JwtService;
import com.petportal.security.WithAppUser;
import com.petportal.service.ClinicService;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ClinicController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
@ActiveProfiles("test")
class ClinicControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ClinicService clinicService;

    @MockBean
    private JwtService jwtService;

    @Test
    @WithAppUser(id = 1, role = Role.ADOPTER)
    void adopterBookValidAppointmentReturns201WithLocation() throws Exception {
        Instant slot = Instant.now().plus(3, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS);
        when(clinicService.book(eq(1L), any(BookAppointmentRequest.class)))
                .thenReturn(new AppointmentResponse(71L, 5L, 2L, slot, "Checkup"));

        mockMvc.perform(post("/api/v1/appointments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"petId":5,"vetId":2,"scheduledAt":"%s","reason":"Checkup"}
                                """.formatted(slot)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/appointments/71"))
                .andExpect(jsonPath("$.id").value(71));
    }

    @Test
    @WithAppUser(id = 1, role = Role.ADOPTER)
    void adopterRecordingVisitReturns403() throws Exception {
        mockMvc.perform(post("/api/v1/pets/5/visits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"vetId":2,"notes":"Annual exam"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithAppUser(id = 3, role = Role.VETERINARIAN)
    void vetRecordVisitReturns201WithLocation() throws Exception {
        when(clinicService.recordVisit(eq(5L), any(RecordVisitRequest.class)))
                .thenReturn(new VisitResponse(88L, 5L, 2L, "Annual exam", Instant.now()));

        mockMvc.perform(post("/api/v1/pets/5/visits")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"vetId":2,"notes":"Annual exam"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/pets/5/visits/88"))
                .andExpect(jsonPath("$.id").value(88));
    }
}
