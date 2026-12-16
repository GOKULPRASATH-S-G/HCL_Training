package com.petportal.adoption;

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

@Entity
@Table(name = "home_visit", indexes = {
        @Index(name = "idx_home_visit_application", columnList = "application_id")
})
public class HomeVisit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", nullable = false)
    private AdoptionApplication application;

    @Column(nullable = false)
    private Instant scheduledAt;

    protected HomeVisit() {
        // required by JPA
    }

    HomeVisit(AdoptionApplication application, Instant scheduledAt) {
        this.application = application;
        this.scheduledAt = scheduledAt;
    }

    public Long getId() { return id; }
    public Instant getScheduledAt() { return scheduledAt; }
}
