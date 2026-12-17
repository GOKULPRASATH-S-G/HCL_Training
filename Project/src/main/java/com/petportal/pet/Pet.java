package com.petportal.pet;

import com.petportal.common.exception.BusinessRuleViolationException;
import com.petportal.owner.Owner;
import com.petportal.shelter.Shelter;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import org.hibernate.annotations.Check;

@Entity
@Table(name = "pet", indexes = {
        @Index(name = "idx_pet_status", columnList = "status"),
        @Index(name = "idx_pet_species", columnList = "species")
})
@Check(name = "chk_pet_adoption_fee", constraints = "adoption_fee >= 0")
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Optimistic lock: two concurrent approvals of the same pet cannot both succeed (NFR-05, NFR-P1). */
    @Version
    private Long version;

    @Column(nullable = false, length = 120)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PetSpecies species;

    @Column(length = 80)
    private String breed;

    @Column(nullable = false)
    private LocalDate birthDate;

    /** Money is BigDecimal stored as DECIMAL(12,2) (NFR-06). */
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal adoptionFee;

    @Column(length = 500)
    private String photoUrl;

    @Convert(converter = PetStatusConverter.class)
    @Column(nullable = false, length = 20)
    private PetStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "shelter_id", nullable = false)
    private Shelter shelter;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id")
    private Owner owner;

    @ElementCollection
    @CollectionTable(name = "pet_trait", joinColumns = @JoinColumn(name = "pet_id"))
    @Column(name = "trait", length = 40)
    private Set<String> traits = new HashSet<>();

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected Pet() {
        // required by JPA
    }

    public Pet(String name, PetSpecies species, String breed, LocalDate birthDate, BigDecimal adoptionFee,
            String photoUrl, Set<String> traits, Shelter shelter) {
        this.name = name;
        this.species = species;
        this.breed = breed;
        this.birthDate = birthDate;
        this.adoptionFee = adoptionFee;
        this.photoUrl = photoUrl;
        this.traits = new HashSet<>(traits);
        this.shelter = shelter;
        this.status = PetStatus.AVAILABLE;
        this.createdAt = Instant.now();
    }

    /** Exhaustive switch over the sealed hierarchy: adding a new status forces a compile error here. */
    public boolean isOpenForAdoption() {
        return switch (status) {
            case PetStatus.Available available -> true;
            case PetStatus.Reserved reserved -> true;
            case PetStatus.Adopted adopted -> false;
        };
    }

    /** Called when a home visit is scheduled for one of the pet's applications. */
    public void reserve() {
        status = switch (status) {
            case PetStatus.Available available -> PetStatus.RESERVED;
            case PetStatus.Reserved reserved -> PetStatus.RESERVED;
            case PetStatus.Adopted adopted ->
                    throw new BusinessRuleViolationException("Pet " + id + " has already been adopted");
        };
    }

    /** Called when an application is approved. A pet can only be adopted once (NFR-P1). */
    public void markAdopted(Owner newOwner) {
        if (!isOpenForAdoption()) {
            throw new BusinessRuleViolationException("Pet " + id + " has already been adopted");
        }
        this.status = PetStatus.ADOPTED;
        this.owner = newOwner;
    }

    /** Updates editable listing fields without altering status, owner, shelter, or species. */
    public void updateDetails(String name, String breed, LocalDate birthDate, BigDecimal adoptionFee,
            Set<String> traits, String photoUrl) {
        Set<String> copiedTraits = traits != null ? new HashSet<>(traits) : Set.of();
        this.name = name;
        this.breed = breed;
        this.birthDate = birthDate;
        this.adoptionFee = adoptionFee;
        this.photoUrl = photoUrl;
        this.traits.clear();
        this.traits.addAll(copiedTraits);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public PetSpecies getSpecies() { return species; }
    public String getBreed() { return breed; }
    public LocalDate getBirthDate() { return birthDate; }
    public BigDecimal getAdoptionFee() { return adoptionFee; }
    public String getPhotoUrl() { return photoUrl; }
    public PetStatus getStatus() { return status; }
    public Shelter getShelter() { return shelter; }
    public Owner getOwner() { return owner; }
    public Set<String> getTraits() { return Collections.unmodifiableSet(traits); }
}
