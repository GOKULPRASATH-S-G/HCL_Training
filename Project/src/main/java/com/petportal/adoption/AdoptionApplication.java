package com.petportal.adoption;

import com.petportal.common.exception.BusinessRuleViolationException;
import com.petportal.owner.Owner;
import com.petportal.pet.Pet;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** Workflow: SUBMITTED -> UNDER_REVIEW -> HOME_VISIT_SCHEDULED -> APPROVED (or REJECTED at any open step). */
@Entity
@Table(name = "adoption_application", indexes = {
        @Index(name = "idx_adoption_application_pet", columnList = "pet_id"),
        @Index(name = "idx_adoption_application_status", columnList = "status")
})
public class AdoptionApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Version
    private Long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "applicant_id", nullable = false)
    private Owner applicant;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ApplicationStatus status;

    @Column(nullable = false, length = 1000)
    private String homeDescription;

    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HomeVisit> homeVisits = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    private Instant decidedAt;

    protected AdoptionApplication() {
        // required by JPA
    }

    public AdoptionApplication(Pet pet, Owner applicant, String homeDescription) {
        this.pet = pet;
        this.applicant = applicant;
        this.homeDescription = homeDescription;
        this.status = ApplicationStatus.SUBMITTED;
        this.createdAt = Instant.now();
    }

    public void startReview() {
        requireStatus(ApplicationStatus.SUBMITTED, "start a review of");
        status = ApplicationStatus.UNDER_REVIEW;
    }

    public HomeVisit scheduleHomeVisit(Instant scheduledAt) {
        requireStatus(ApplicationStatus.UNDER_REVIEW, "schedule a home visit for");
        HomeVisit visit = new HomeVisit(this, scheduledAt);
        homeVisits.add(visit);
        status = ApplicationStatus.HOME_VISIT_SCHEDULED;
        return visit;
    }

    public void approve() {
        requireStatus(ApplicationStatus.HOME_VISIT_SCHEDULED, "approve");
        status = ApplicationStatus.APPROVED;
        decidedAt = Instant.now();
    }

    public void reject() {
        if (status == ApplicationStatus.APPROVED || status == ApplicationStatus.REJECTED) {
            throw new BusinessRuleViolationException("Application " + id + " has already been decided");
        }
        status = ApplicationStatus.REJECTED;
        decidedAt = Instant.now();
    }

    public boolean isApproved() {
        return status == ApplicationStatus.APPROVED;
    }

    private void requireStatus(ApplicationStatus expected, String action) {
        if (status != expected) {
            throw new BusinessRuleViolationException(
                    "Cannot " + action + " application " + id + " while it is " + status);
        }
    }

    public Long getId() { return id; }
    public Pet getPet() { return pet; }
    public Owner getApplicant() { return applicant; }
    public ApplicationStatus getStatus() { return status; }
    public List<HomeVisit> getHomeVisits() { return homeVisits; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getDecidedAt() { return decidedAt; }
}
