package com.petportal.clinic;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.petportal.pet.Pet;
import com.petportal.pet.PetRepository;
import com.petportal.pet.PetSpecies;
import com.petportal.shelter.Shelter;
import com.petportal.shelter.ShelterRepository;
import com.petportal.vet.Vet;
import com.petportal.vet.VetRepository;
import java.math.BigDecimal;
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

    @Test
    void visitsPageReturnsPaginatedSortedResultsAndCapsMaxSize() throws Exception {
        Shelter shelter = shelterRepository.save(new Shelter("Visit Page Shelter", "Pune"));
        Pet pet = petRepository.save(new Pet("Milo", PetSpecies.CAT, "Tabby",
                LocalDate.of(2023, 5, 10), new BigDecimal("75.00"), null, Set.of("gentle"), shelter));
        Vet vet = vetRepository.save(new Vet("Dr. Visit", "VET-PAGE-01"));

        for (int i = 1; i <= 5; i++) {
            visitRecordRepository.save(new VisitRecord(pet, vet, "Visit note " + i));
            Thread.sleep(5);
        }

        mockMvc.perform(get("/api/v1/pets/{petId}/visits/page", pet.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.content[0].notes").value("Visit note 5"))
                .andExpect(jsonPath("$.content[4].notes").value("Visit note 1"));

        mockMvc.perform(get("/api/v1/pets/{petId}/visits/page", pet.getId())
                        .param("page", "1")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalPages").value(3))
                .andExpect(jsonPath("$.content[0].notes").value("Visit note 3"))
                .andExpect(jsonPath("$.content[1].notes").value("Visit note 2"));

        mockMvc.perform(get("/api/v1/pets/{petId}/visits/page", pet.getId())
                        .param("size", "500"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.size").value(100));

        mockMvc.perform(get("/api/v1/pets/{petId}/visits/page", 999_999L))
                .andExpect(status().isNotFound());
    }
}
