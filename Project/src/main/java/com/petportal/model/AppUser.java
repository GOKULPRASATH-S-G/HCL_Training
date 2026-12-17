package com.petportal.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.util.Locale;

/** Demo role-assignment user record (not an authentication account). */
@Entity
@Table(name = "app_user")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 160)
    private String email;

    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Role role;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vet_id")
    private Vet vet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shelter_id")
    private Shelter shelter;

    protected AppUser() {
        // required by JPA
    }

    public AppUser(String email, String fullName, Role role, Vet vet, Shelter shelter) {
        this.email = normalizeEmail(email);
        this.fullName = fullName;
        this.role = role;
        this.vet = vet;
        this.shelter = shelter;
    }

    @PrePersist
    @PreUpdate
    void normalizeBeforeSave() {
        this.email = normalizeEmail(this.email);
    }

    private static String normalizeEmail(String rawEmail) {
        return rawEmail == null ? null : rawEmail.trim().toLowerCase(Locale.ROOT);
    }

    public void updateDetails(String email, String fullName, Role role, Vet vet, Shelter shelter) {
        this.email = normalizeEmail(email);
        this.fullName = fullName;
        this.role = role;
        this.vet = vet;
        this.shelter = shelter;
    }

    public Long getId() { return id; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public Role getRole() { return role; }
    public Vet getVet() { return vet; }
    public Shelter getShelter() { return shelter; }
}
