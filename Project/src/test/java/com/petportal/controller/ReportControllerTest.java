package com.petportal.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.petportal.config.SecurityConfig;
import com.petportal.dto.AdoptionSummary;
import com.petportal.model.Role;
import com.petportal.security.JwtAuthenticationFilter;
import com.petportal.security.JwtService;
import com.petportal.security.WithAppUser;
import com.petportal.service.ReportService;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ReportController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
@ActiveProfiles("test")
class ReportControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ReportService reportService;

    @MockBean
    private JwtService jwtService;

    @Test
    @WithAppUser(id = 2, role = Role.SHELTER_STAFF)
    void nonAdminGets403() throws Exception {
        mockMvc.perform(get("/api/v1/reports/adoptions/summary"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithAppUser(id = 1, role = Role.ADMIN)
    void adminGetsAdoptionSummary200() throws Exception {
        when(reportService.summary()).thenReturn(
                new AdoptionSummary(4L, Map.of("APPROVED", 2L), Map.of("Hope Shelter", 2L)));

        mockMvc.perform(get("/api/v1/reports/adoptions/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalApplications").value(4));
    }
}
