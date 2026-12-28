package com.petportal.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.petportal.model.Pet;
import com.petportal.model.PetSpecies;
import com.petportal.model.Shelter;
import com.petportal.model.Vaccination;
import com.petportal.model.Vet;
import com.petportal.repository.VaccinationRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VaccinationReminderServiceTest {

    private static final Instant FIXED_INSTANT = Instant.parse("2026-06-15T08:00:00Z");

    @Mock
    private VaccinationRepository vaccinationRepository;

    private Clock fixedClock;
    private VaccinationReminderService reminderService;
    private Vaccination firstDue;
    private Vaccination secondDue;

    @BeforeEach
    void setUp() {
        fixedClock = Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);
        reminderService = new VaccinationReminderService(vaccinationRepository, fixedClock, 7);

        Shelter shelter = new Shelter("Reminder Shelter", "Mumbai");
        Pet dog = new Pet("Rocky", PetSpecies.DOG, "Labrador", LocalDate.of(2024, 1, 1), null, Set.of("friendly"), shelter);
        Vet vet = new Vet("Dr. Iyer", "LIC-555");

        firstDue = spy(new Vaccination(dog, vet, "Rabies", LocalDate.of(2025, 6, 16), LocalDate.of(2026, 6, 16)));
        secondDue = spy(new Vaccination(dog, vet, "DHPP", LocalDate.of(2025, 6, 20), LocalDate.of(2026, 6, 20)));
    }

    @Test
    void sendDueRemindersStampsExactClockInstantOnAllDueVaccinations() {
        LocalDate today = LocalDate.now(fixedClock);
        when(vaccinationRepository.findByNextDueOnBetweenAndReminderSentAtIsNull(today, today.plusDays(7)))
                .thenReturn(List.of(firstDue, secondDue));

        int dispatched = reminderService.sendDueReminders();

        assertThat(dispatched).isEqualTo(2);

        ArgumentCaptor<Instant> firstCaptor = ArgumentCaptor.forClass(Instant.class);
        ArgumentCaptor<Instant> secondCaptor = ArgumentCaptor.forClass(Instant.class);
        verify(firstDue).markReminderSent(firstCaptor.capture());
        verify(secondDue).markReminderSent(secondCaptor.capture());

        assertThat(firstCaptor.getValue()).isEqualTo(FIXED_INSTANT);
        assertThat(secondCaptor.getValue()).isEqualTo(FIXED_INSTANT);
        assertThat(firstDue.getReminderSentAt()).isEqualTo(FIXED_INSTANT);
        assertThat(secondDue.getReminderSentAt()).isEqualTo(FIXED_INSTANT);
    }
}
