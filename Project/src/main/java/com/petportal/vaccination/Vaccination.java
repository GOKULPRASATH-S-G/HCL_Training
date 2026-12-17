package com.petportal.vaccination;

import com.petportal.pet.Pet;
import com.petportal.vet.Vet;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "vaccination", indexes = {
        @Index(name = "idx_vaccination_pet", columnList = "pet_id"),
        @Index(name = "idx_vaccination_next_due_on", columnList = "next_due_on")
})
@Check(name = "chk_vaccination_due_date", constraints = "next_due_on IS NULL OR next_due_on >= administered_on")
public class Vaccination {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vet_id", nullable = false)
    private Vet vet;

    @Column(nullable = false, length = 120)
    private String vaccineName;

    @Column(nullable = false)
    private LocalDate administeredOn;

    private LocalDate nextDueOn;

    /** Set by the reminder job so the same reminder is never sent twice (NFR-P3). */
    private Instant reminderSentAt;

    protected Vaccination() {
        // required by JPA
    }

    public Vaccination(Pet pet, Vet vet, String vaccineName, LocalDate administeredOn, LocalDate nextDueOn) {
        this.pet = pet;
        this.vet = vet;
        this.vaccineName = vaccineName;
        this.administeredOn = administeredOn;
        this.nextDueOn = nextDueOn;
    }

    public void markReminderSent(Instant sentAt) {
        this.reminderSentAt = sentAt;
    }

    /** Updates dose details and clears reminderSentAt when nextDueOn changes so reminders can re-fire. */
    public void updateDetails(String vaccineName, LocalDate administeredOn, LocalDate nextDueOn) {
        if (!Objects.equals(this.nextDueOn, nextDueOn)) {
            this.reminderSentAt = null;
        }
        this.vaccineName = vaccineName;
        this.administeredOn = administeredOn;
        this.nextDueOn = nextDueOn;
    }

    public Long getId() { return id; }
    public Pet getPet() { return pet; }
    public String getVaccineName() { return vaccineName; }
    public LocalDate getAdministeredOn() { return administeredOn; }
    public LocalDate getNextDueOn() { return nextDueOn; }
    public Instant getReminderSentAt() { return reminderSentAt; }
}
