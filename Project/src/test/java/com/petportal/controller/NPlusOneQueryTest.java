package com.petportal.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.petportal.model.VisitRecord;
import com.petportal.repository.VisitRecordRepository;
import com.petportal.model.Owner;
import com.petportal.repository.OwnerRepository;
import com.petportal.model.Pet;
import com.petportal.repository.PetRepository;
import com.petportal.model.PetSpecies;
import com.petportal.model.Shelter;
import com.petportal.repository.ShelterRepository;
import com.petportal.model.AppUser;
import com.petportal.model.Role;
import com.petportal.model.Vet;
import com.petportal.repository.AppUserRepository;
import com.petportal.repository.VetRepository;
import com.petportal.security.JwtService;
import jakarta.persistence.EntityManagerFactory;
import java.time.LocalDate;
import java.util.Set;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import com.petportal.model.AdoptionApplication;
import com.petportal.repository.AdoptionApplicationRepository;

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

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private JwtService jwtService;

    @Test
    void listEndpointsAvoidNPlusOneQueries() throws Exception {
        AppUser admin = appUserRepository.findByEmailIgnoreCase("admin@petportal.local")
                .orElseGet(() -> appUserRepository.save(
                        new AppUser("admin@petportal.local", "Portal Admin", Role.ADMIN, null, null)));
        String adminBearer = "Bearer " + jwtService.generateAccessToken(admin);

        Shelter shelter = shelterRepository.save(new Shelter("Query Test Shelter", "Bengaluru"));
        Pet pet = petRepository.save(new Pet("Buddy", PetSpecies.DOG, "Beagle",
                LocalDate.of(2023, 2, 1), null, Set.of("friendly", "calm"), shelter));

        for (int i = 0; i < 10; i++) {
            petRepository.save(new Pet("Pet-" + i, PetSpecies.CAT, "DSH",
                    LocalDate.of(2024, 1, 1), null, Set.of("playful"), shelter));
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
        mockMvc.perform(get("/api/v1/adoptions")
                        .header("Authorization", adminBearer)
                        .param("size", "20"))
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
        mockMvc.perform(get("/api/v1/pets/{petId}/visits", pet.getId())
                        .header("Authorization", adminBearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(10));
        long visitQueries = stats.getPrepareStatementCount();
        System.out.println("SQL statements for 10 visits: " + visitQueries);
        assertThat(visitQueries).isLessThanOrEqualTo(3);
    }
}
