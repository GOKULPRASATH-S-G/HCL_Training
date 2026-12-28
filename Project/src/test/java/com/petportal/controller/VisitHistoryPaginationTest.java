package com.petportal.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.petportal.model.Pet;
import com.petportal.repository.PetRepository;
import com.petportal.model.PetSpecies;
import com.petportal.model.Shelter;
import com.petportal.repository.ShelterRepository;
import com.petportal.model.AppUser;
import com.petportal.model.Role;
import com.petportal.model.Vet;
import com.petportal.model.VisitRecord;
import com.petportal.repository.AppUserRepository;
import com.petportal.repository.VetRepository;
import com.petportal.repository.VisitRecordRepository;
import com.petportal.security.JwtService;
import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class VisitHistoryPaginationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ShelterRepository shelterRepository;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private VetRepository vetRepository;

    @Autowired
    private VisitRecordRepository visitRecordRepository;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private JwtService jwtService;

    @Test
    void visitsPageReturnsPaginatedSortedResultsAndCapsMaxSize() throws Exception {
        AppUser vetUser = appUserRepository.findByEmailIgnoreCase("vet@petportal.local")
                .orElseGet(() -> appUserRepository.save(
                        new AppUser("vet@petportal.local", "Clinic Vet", Role.VETERINARIAN, null, null)));
        String vetBearer = "Bearer " + jwtService.generateAccessToken(vetUser);

        Shelter shelter = shelterRepository.save(new Shelter("Visit Page Shelter", "Pune"));
        Pet pet = petRepository.save(new Pet("Milo", PetSpecies.CAT, "Tabby",
                LocalDate.of(2023, 5, 10), null, Set.of("gentle"), shelter));
        Vet vet = vetRepository.save(new Vet("Dr. Visit", "VET-PAGE-01"));

        for (int i = 1; i <= 5; i++) {
            visitRecordRepository.save(new VisitRecord(pet, vet, "Visit note " + i));
            Thread.sleep(5);
        }

        mockMvc.perform(get("/api/v1/pets/{petId}/visits/page", pet.getId())
                        .header("Authorization", vetBearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.content[0].notes").value("Visit note 5"))
                .andExpect(jsonPath("$.content[4].notes").value("Visit note 1"));

        mockMvc.perform(get("/api/v1/pets/{petId}/visits/page", pet.getId())
                        .header("Authorization", vetBearer)
                        .param("page", "1")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.content[0].notes").value("Visit note 3"))
                .andExpect(jsonPath("$.content[1].notes").value("Visit note 2"));

        mockMvc.perform(get("/api/v1/pets/{petId}/visits/page", pet.getId())
                        .header("Authorization", vetBearer)
                        .param("size", "500"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(100));

        mockMvc.perform(get("/api/v1/pets/{petId}/visits/page", 999_999L)
                        .header("Authorization", vetBearer))
                .andExpect(status().isNotFound());
    }
}
