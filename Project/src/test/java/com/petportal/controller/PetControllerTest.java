package com.petportal.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.petportal.config.SecurityConfig;
import com.petportal.dto.PageResponse;
import com.petportal.dto.PetDtos.CreatePetRequest;
import com.petportal.dto.PetDtos.PetResponse;
import com.petportal.model.PetSpecies;
import com.petportal.model.Role;
import com.petportal.security.JwtAuthenticationFilter;
import com.petportal.security.JwtService;
import com.petportal.security.WithAppUser;
import com.petportal.service.PetService;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PetController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
@ActiveProfiles("test")
class PetControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PetService petService;

    @MockBean
    private JwtService jwtService;

    @Test
    void anonymousGetListReturns200WithPageFields() throws Exception {
        PetResponse pet = new PetResponse(
                1L, "Bruno", PetSpecies.DOG, "Labrador",
                LocalDate.of(2023, 3, 1), "AVAILABLE", 1L, null, Set.of("friendly"));
        when(petService.search(any(), any(), any()))
                .thenReturn(new PageResponse<>(List.of(pet), 0, 20, 1L, 1));

        mockMvc.perform(get("/api/v1/pets"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].name").value("Bruno"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    @WithAppUser(id = 1, role = Role.ADOPTER)
    void adopterPostReturns403() throws Exception {
        mockMvc.perform(post("/api/v1/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Bruno","species":"DOG","birthDate":"2023-03-01","shelterId":1}
                                """))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    @WithAppUser(id = 2, role = Role.SHELTER_STAFF)
    void shelterStaffPostValidBodyReturns201WithLocation() throws Exception {
        PetResponse created = new PetResponse(
                12L, "Bruno", PetSpecies.DOG, "Labrador",
                LocalDate.of(2023, 3, 1), "AVAILABLE", 1L, null, Set.of("friendly"));
        when(petService.create(any(CreatePetRequest.class))).thenReturn(created);

        mockMvc.perform(post("/api/v1/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Bruno","species":"DOG","breed":"Labrador","birthDate":"2023-03-01","shelterId":1,"traits":["friendly"]}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/pets/12"))
                .andExpect(jsonPath("$.id").value(12))
                .andExpect(jsonPath("$.name").value("Bruno"));
    }

    @Test
    @WithAppUser(id = 2, role = Role.SHELTER_STAFF)
    void invalidBodyReturns400WithErrors() throws Exception {
        mockMvc.perform(post("/api/v1/pets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","species":"DOG"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.errors").isArray())
                .andExpect(jsonPath("$.errors").isNotEmpty());
    }
}
