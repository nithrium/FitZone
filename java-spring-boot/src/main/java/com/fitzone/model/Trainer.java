package com.fitzone.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.SecondaryTable;

/**
 * Trainer domain entity inheriting from abstract User and storing
 * trainer-specific attributes in the secondary 'trainers' table.
 */
@Entity
@DiscriminatorValue("TRAINER")
@SecondaryTable(name = "trainers", pkJoinColumns = @PrimaryKeyJoinColumn(name = "user_id"))
public class Trainer extends User {

    @Column(table = "trainers", name = "specialization", nullable = false, length = 120)
    private String specialization = "Strength & Conditioning";

    @Column(table = "trainers", name = "experience_years", nullable = false)
    private Integer experienceYears = 1;

    @Column(table = "trainers", name = "profile_image_url", length = 500)
    private String profileImageUrl;

    @Column(table = "trainers", name = "bio", columnDefinition = "TEXT")
    private String bio;

    public Trainer() {
        super();
    }

    public Trainer(String fullName, String email, String phone, String passwordHash,
                   String specialization, Integer experienceYears, String profileImageUrl, String bio) {
        super(fullName, email, phone, passwordHash);
        this.specialization = specialization;
        this.experienceYears = experienceYears;
        this.profileImageUrl = profileImageUrl;
        this.bio = bio;
    }

    @Override
    public String getDashboardType() {
        return "TRAINER_DASHBOARD";
    }

    @Override
    public String getDefaultRedirectUrl() {
        return "/trainer/dashboard";
    }

    @Override
    public String getRoleDisplayName() {
        return "Certified Trainer";
    }

    @Override
    public String getProfileSummary() {
        return getFullName() + " (" + specialization + ", " + experienceYears + " yrs exp)";
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public Integer getExperienceYears() {
        return experienceYears;
    }

    public void setExperienceYears(Integer experienceYears) {
        this.experienceYears = experienceYears;
    }

    public String getProfileImageUrl() {
        return profileImageUrl;
    }

    public void setProfileImageUrl(String profileImageUrl) {
        this.profileImageUrl = profileImageUrl;
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio;
    }
}
