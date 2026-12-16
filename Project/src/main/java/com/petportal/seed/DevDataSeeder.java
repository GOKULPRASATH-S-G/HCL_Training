package com.petportal.seed;

import com.petportal.pet.PetProfileFactory;
import com.petportal.pet.PetRepository;
import com.petportal.pet.PetSpecies;
import com.petportal.pet.dto.PetDtos.CreatePetRequest;
import com.petportal.shelter.Shelter;
import com.petportal.shelter.ShelterRepository;
import com.petportal.vet.Vet;
import com.petportal.vet.VetRepository;
import java.time.LocalDate;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/** Development-only sample data so the demo has something to show. Runs only when the DB is empty. */
@Component
@Profile("dev")
public class DevDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DevDataSeeder.class);

    private final ShelterRepository shelterRepository;
    private final VetRepository vetRepository;
    private final PetRepository petRepository;
    private final PetProfileFactory petProfileFactory;

    public DevDataSeeder(ShelterRepository shelterRepository, VetRepository vetRepository,
            PetRepository petRepository, PetProfileFactory petProfileFactory) {
        this.shelterRepository = shelterRepository;
        this.vetRepository = vetRepository;
        this.petRepository = petRepository;
        this.petProfileFactory = petProfileFactory;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (shelterRepository.count() > 0) {
            return;
        }
        Shelter shelter = shelterRepository.save(new Shelter("Hope Paws Shelter", "Bengaluru"));
        vetRepository.save(new Vet("Dr. Asha Menon", "VET-1001"));

        List<CreatePetRequest> seeds = List.of(
                new CreatePetRequest("Bruno", PetSpecies.DOG, "Labrador mix", LocalDate.of(2023, 3, 1),
                        shelter.getId(), null, List.of("friendly", "energetic"), null),
                new CreatePetRequest("Coco", PetSpecies.DOG, "Indian pariah", LocalDate.of(2024, 6, 15),
                        shelter.getId(), null, List.of("calm", "good with kids"), null),
                new CreatePetRequest("Luna", PetSpecies.CAT, "Domestic shorthair", LocalDate.of(2025, 1, 10),
                        shelter.getId(), null, List.of("curious"), null),
                new CreatePetRequest("Milo", PetSpecies.CAT, "Persian mix", LocalDate.of(2024, 9, 1),
                        shelter.getId(), null, List.of("quiet", "indoor"), null));

        seeds.stream()
                .map(seed -> petProfileFactory.create(seed, shelter))
                .forEach(petRepository::save);

        log.info("Seeded development data: {} pets, 1 shelter, 1 vet", seeds.size());
    }
}
