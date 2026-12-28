package com.petportal.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.petportal.config.SecurityConfig;
import com.petportal.dto.VaccinationDtos.RecordVaccinationRequest;
import com.petportal.dto.VaccinationDtos.VaccinationResponse;
import com.petportal.model.Role;
import com.petportal.security.JwtAuthenticationFilter;
import com.petportal.security.JwtService;
import com.petportal.security.WithAppUser;
import com.petportal.service.VaccinationService;
import com.petportal.strategy.VaccineScheduleStrategy.VaccineDose;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(VaccinationController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
@ActiveProfiles("test")
class VaccinationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private VaccinationService vaccinationService;

    @MockBean
    private JwtService jwtService;

    @Test
    @WithAppUser(id = 1, role = Role.ADOPTER)
    void adopterRecordingVaccinationReturns403() throws Exception {
        mockMvc.perform(post("/api/v1/pets/5/vaccinations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"vetId":2,"vaccineName":"Rabies","administeredOn":"2026-01-10","nextDueOn":"2027-01-10"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithAppUser(id = 3, role = Role.VETERINARIAN)
    void vetRecordVaccinationReturns201WithLocation() throws Exception {
        when(vaccinationService.record(eq(5L), any(RecordVaccinationRequest.class)))
                .thenReturn(new VaccinationResponse(
                        41L, 5L, "Rabies", LocalDate.of(2026, 1, 10), LocalDate.of(2027, 1, 10), null));

        mockMvc.perform(post("/api/v1/pets/5/vaccinations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"vetId":2,"vaccineName":"Rabies","administeredOn":"2026-01-10","nextDueOn":"2027-01-10"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/pets/5/vaccinations/41"))
                .andExpect(jsonPath("$.id").value(41));
    }

    @Test
    @WithAppUser(id = 1, role = Role.ADOPTER)
    void authenticatedUserCanViewSchedule() throws Exception {
        when(vaccinationService.schedule(5L))
                .thenReturn(List.of(new VaccineDose("DHPP", 1, LocalDate.of(2026, 3, 1))));

        mockMvc.perform(get("/api/v1/pets/5/vaccination-schedule"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].vaccineName").value("DHPP"));
    }
}
