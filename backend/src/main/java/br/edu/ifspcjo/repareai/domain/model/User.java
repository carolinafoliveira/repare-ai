package br.edu.ifspcjo.repareai.domain.model;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

@Entity
@Table(name = "users", indexes = @Index(name = "uk_users_email", columnList = "email", unique = true))
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 254)
    private String email;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Gender gender;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false, length = 100)
    private String neighborhood;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserProfile profile;

    @Column(name = "display_name", length = 100)
    private String displayName;

    protected User() {
    }

    public User(
            String name,
            String email,
            String passwordHash,
            LocalDate birthDate,
            Gender gender,
            String neighborhood,
            UserProfile profile,
            String displayName) {
        this.name = name;
        this.email = email;
        this.passwordHash = passwordHash;
        this.birthDate = birthDate;
        this.gender = gender;
        this.neighborhood = neighborhood;
        this.profile = profile;
        this.displayName = displayName;
        this.active = true;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public Gender getGender() {
        return gender;
    }

    public boolean isActive() {
        return active;
    }

    public String getNeighborhood() {
        return neighborhood;
    }

    public UserProfile getProfile() {
        return profile;
    }

    public String getDisplayName() {
        return displayName;
    }
}
