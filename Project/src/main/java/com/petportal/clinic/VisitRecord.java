package com.petportal.clinic;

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

/** FR6: the vet's notes from a medical visit. */
@Entity
@Table(name = "visit_record", indexes = {
        @Index(name = "idx_visit_record_pet", columnList = "pet_id")
})
public class VisitRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vet_id", nullable = false)
    private Vet vet;

    @Column(nullable = false)
    private Instant visitedAt;

    @Column(nullable = false, length = 4000)
    private String notes;

    protected VisitRecord() {
        // required by JPA
    }

    public VisitRecord(Pet pet, Vet vet, String notes) {
        this.pet = pet;
        this.vet = vet;
        this.notes = notes;
        this.visitedAt = Instant.now();
    }

    public Long getId() { return id; }
    public Pet getPet() { return pet; }
    public Vet getVet() { return vet; }
    public Instant getVisitedAt() { return visitedAt; }
    public String getNotes() { return notes; }
}
