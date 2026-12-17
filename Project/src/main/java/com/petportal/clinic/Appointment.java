package com.petportal.clinic;

import com.petportal.owner.Owner;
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
import jakarta.persistence.UniqueConstraint;
import java.time.Instant;

/** The unique constraint on (vet, time) is the database-level guard against double-booking (NFR-05). */
@Entity
@Table(name = "appointment",
        uniqueConstraints = @UniqueConstraint(name = "uk_appointment_vet_slot", columnNames = {"vet_id", "scheduled_at"}),
        indexes = {
                @Index(name = "idx_appointment_pet", columnList = "pet_id"),
                @Index(name = "idx_appointment_owner", columnList = "owner_id")
        })
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private Owner owner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vet_id", nullable = false)
    private Vet vet;

    @Column(name = "scheduled_at", nullable = false)
    private Instant scheduledAt;

    @Column(nullable = false, length = 500)
    private String reason;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected Appointment() {
        // required by JPA
    }

    public Appointment(Pet pet, Owner owner, Vet vet, Instant scheduledAt, String reason) {
        this.pet = pet;
        this.owner = owner;
        this.vet = vet;
        this.scheduledAt = scheduledAt;
        this.reason = reason;
        this.createdAt = Instant.now();
    }

    public void reschedule(Instant scheduledAt, String reason) {
        this.scheduledAt = scheduledAt;
        this.reason = reason;
    }

    public Long getId() { return id; }
    public Pet getPet() { return pet; }
    public Owner getOwner() { return owner; }
    public Vet getVet() { return vet; }
    public Instant getScheduledAt() { return scheduledAt; }
    public String getReason() { return reason; }
}
