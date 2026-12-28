package com.petportal.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.petportal.common.exception.ResourceNotFoundException;
import com.petportal.config.SecurityConfig;
import com.petportal.dto.AdoptionDtos.ApplicationResponse;
import com.petportal.dto.AdoptionDtos.SubmitApplicationRequest;
import com.petportal.model.ApplicationStatus;
import com.petportal.model.Role;
import com.petportal.security.AuthenticatedUser;
import com.petportal.security.JwtAuthenticationFilter;
import com.petportal.security.JwtService;
import com.petportal.security.WithAppUser;
import com.petportal.service.AdoptionService;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AdoptionController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
@ActiveProfiles("test")
class AdoptionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AdoptionService adoptionService;

    @MockBean
    private JwtService jwtService;

    @Test
    void noTokenReturns401ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/adoptions"))
                .andExpect(status().isUnauthorized())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value(SecurityConfig.UNAUTHORIZED_TYPE))
                .andExpect(jsonPath("$.status").value(401));
    }

    @Test
    @WithAppUser(id = 1, role = Role.ADOPTER)
    void adopterCallingApproveReturns403() throws Exception {
        mockMvc.perform(post("/api/v1/adoptions/10/approve"))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value(SecurityConfig.FORBIDDEN_TYPE))
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithAppUser(id = 2, role = Role.SHELTER_STAFF)
    void shelterStaffApproveReturns200() throws Exception {
        ApplicationResponse approved = new ApplicationResponse(
                10L, 5L, ApplicationStatus.APPROVED, List.of(), Instant.now(), Instant.now());
        when(adoptionService.approve(10L)).thenReturn(approved);

        mockMvc.perform(post("/api/v1/adoptions/10/approve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.status").value("APPROVED"));
    }

    @Test
    @WithAppUser(id = 1, role = Role.ADOPTER)
    void adopterSubmitWithValidBodyReturns201WithLocation() throws Exception {
        ApplicationResponse created = new ApplicationResponse(
                55L, 3L, ApplicationStatus.SUBMITTED, List.of(), Instant.now(), null);
        when(adoptionService.submit(eq(1L), any(SubmitApplicationRequest.class))).thenReturn(created);

        mockMvc.perform(post("/api/v1/adoptions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"petId":3,"homeDescription":"Quiet apartment with balcony"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/adoptions/55"))
                .andExpect(jsonPath("$.id").value(55))
                .andExpect(jsonPath("$.status").value("SUBMITTED"));
    }

    @Test
    @WithAppUser(id = 1, role = Role.ADOPTER)
    void invalidBodyReturns400WithErrors() throws Exception {
        mockMvc.perform(post("/api/v1/adoptions")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors.length()").value(2));
    }

    @Test
    @WithAppUser(id = 1, role = Role.ADOPTER)
    void unknownApplicationReturns404() throws Exception {
        when(adoptionService.get(eq(999L), any(AuthenticatedUser.class)))
                .thenThrow(new ResourceNotFoundException("Application", 999L));

        mockMvc.perform(get("/api/v1/adoptions/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404));
    }
}
