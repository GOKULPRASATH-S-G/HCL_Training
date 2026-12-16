package com.petportal.adoption;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.petportal.clinic.VisitRecord;
import com.petportal.clinic.VisitRecordRepository;
import com.petportal.owner.Owner;
import com.petportal.owner.OwnerRepository;
import com.petportal.pet.Pet;
import com.petportal.pet.PetRepository;
import com.petportal.pet.PetSpecies;
import com.petportal.shelter.Shelter;
import com.petportal.shelter.ShelterRepository;
import com.petportal.vet.Vet;
import com.petportal.vet.VetRepository;
import jakarta.persistence.EntityManagerFactory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class NPlusOneQueryTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Autowired
    private ShelterRepository shelterRepository;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private OwnerRepository ownerRepository;

    @Autowired
    private AdoptionApplicationRepository applicationRepository;

    @Autowired
    private VetRepository vetRepository;

    @Autowired
    private VisitRecordRepository visitRecordRepository;

    @Test
    void listEndpointsAvoidNPlusOneQueries() throws Exception {
        Shelter shelter = shelterRepository.save(new Shelter("Query Test Shelter", "Bengaluru"));
        Pet pet = petRepository.save(new Pet("Buddy", PetSpecies.DOG, "Beagle",
                LocalDate.of(2023, 2, 1), new BigDecimal("100.00"), null, Set.of("friendly", "calm"), shelter));

        for (int i = 0; i < 10; i++) {
            petRepository.save(new Pet("Pet-" + i, PetSpecies.CAT, "DSH",
                    LocalDate.of(2024, 1, 1), new BigDecimal("50.00"), null, Set.of("playful"), shelter));
        }

        for (int i = 0; i < 20; i++) {
            Owner applicant = ownerRepository.save(
                    new Owner("Applicant " + i, "nplusone-" + i + "@example.com", "+91 90000 0000" + (i % 10)));
            applicationRepository.save(new AdoptionApplication(pet, applicant, "Home description " + i));
        }

        Vet vet = vetRepository.save(new Vet("Dr. Query", "VET-NPLUS1"));
        for (int i = 0; i < 10; i++) {
            visitRecordRepository.save(new VisitRecord(pet, vet, "Checkup " + i));
        }

        Statistics stats = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        assertThat(stats.isStatisticsEnabled()).isTrue();

        stats.clear();
        mockMvc.perform(get("/api/v1/adoptions").param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(20));
        long adoptionQueries = stats.getPrepareStatementCount();
        System.out.println("SQL statements for 20 adoptions: " + adoptionQueries);
        assertThat(adoptionQueries).isLessThanOrEqualTo(3);

        stats.clear();
        mockMvc.perform(get("/api/v1/pets").param("size", "20"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(org.hamcrest.Matchers.greaterThanOrEqualTo(11)));
        long petQueries = stats.getPrepareStatementCount();
        System.out.println("SQL statements for pets list: " + petQueries);
        assertThat(petQueries).isLessThanOrEqualTo(3);

        stats.clear();
        mockMvc.perform(get("/api/v1/pets/{petId}/visits", pet.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(10));
        long visitQueries = stats.getPrepareStatementCount();
        System.out.println("SQL statements for 10 visits: " + visitQueries);
        assertThat(visitQueries).isLessThanOrEqualTo(3);
    }
}
