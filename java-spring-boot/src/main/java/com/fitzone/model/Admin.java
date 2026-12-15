package com.fitzone.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Admin domain entity inheriting from abstract User.
 * Demonstrates Inheritance and Polymorphism.
 */
@Entity
@DiscriminatorValue("ADMIN")
public class Admin extends User {

    @Column(name = "admin_level", length = 40)
    private String adminLevel = "SUPER_ADMIN";

    public Admin() {
        super();
    }

    public Admin(String fullName, String email, String phone, String passwordHash, String adminLevel) {
        super(fullName, email, phone, passwordHash);
        this.adminLevel = adminLevel;
    }

    @Override
    public String getDashboardType() {
        return "ADMIN_DASHBOARD";
    }

    @Override
    public String getDefaultRedirectUrl() {
        return "/admin/dashboard";
    }

    @Override
    public String getRoleDisplayName() {
        return "System Administrator";
    }

    @Override
    public String getProfileSummary() {
        return "Admin (" + (adminLevel != null ? adminLevel : "STANDARD") + ") - " + getFullName();
    }

    public String getAdminLevel() {
        return adminLevel;
    }

    public void setAdminLevel(String adminLevel) {
        this.adminLevel = adminLevel;
    }
}
