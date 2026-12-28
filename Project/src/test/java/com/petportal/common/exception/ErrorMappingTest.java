package com.petportal.common.exception;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.petportal.model.AppUser;
import com.petportal.model.Role;
import com.petportal.repository.AppUserRepository;
import com.petportal.security.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class ErrorMappingTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private JwtService jwtService;

    @Test
    void typeMismatchReturns400ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/pets/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Invalid parameter"));
    }

    @Test
    void malformedJsonReturns400ProblemDetail() throws Exception {
        AppUser staff = appUserRepository.findByEmailIgnoreCase("staff@petportal.local")
                .orElseGet(() -> appUserRepository.save(
                        new AppUser("staff@petportal.local", "Shelter Staff", Role.SHELTER_STAFF, null, null)));
        mockMvc.perform(post("/api/v1/pets")
                        .header("Authorization", "Bearer " + jwtService.generateAccessToken(staff))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{bad json"))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Malformed request body"));
    }

    @Test
    void methodNotSupportedReturns405ProblemDetail() throws Exception {
        AppUser staff = appUserRepository.findByEmailIgnoreCase("staff@petportal.local")
                .orElseGet(() -> appUserRepository.save(
                        new AppUser("staff@petportal.local", "Shelter Staff", Role.SHELTER_STAFF, null, null)));
        mockMvc.perform(put("/api/v1/pets")
                        .header("Authorization", "Bearer " + jwtService.generateAccessToken(staff)))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(405))
                .andExpect(jsonPath("$.title").value("Method not allowed"));
    }
}
