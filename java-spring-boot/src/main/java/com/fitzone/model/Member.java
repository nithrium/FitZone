package com.fitzone.model;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

/**
 * Member domain entity inheriting from abstract User.
 * Demonstrates Inheritance and Polymorphism.
 */
@Entity
@DiscriminatorValue("MEMBER")
public class Member extends User {

    @Column(name = "membership_number", unique = true, length = 40)
    private String membershipNumber;

    @Column(name = "emergency_contact", length = 120)
    private String emergencyContact;

    public Member() {
        super();
    }

    public Member(String fullName, String email, String phone, String passwordHash) {
        super(fullName, email, phone, passwordHash);
    }

    @Override
    public String getDashboardType() {
        return "MEMBER_DASHBOARD";
    }

    @Override
    public String getDefaultRedirectUrl() {
        return "/member/dashboard";
    }

    @Override
    public String getRoleDisplayName() {
        return "Gym Member";
    }

    @Override
    public String getProfileSummary() {
        return "Member #" + (membershipNumber != null ? membershipNumber : "NEW") + " - " + getFullName();
    }

    public String getMembershipNumber() {
        return membershipNumber;
    }

    public void setMembershipNumber(String membershipNumber) {
        this.membershipNumber = membershipNumber;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public void setEmergencyContact(String emergencyContact) {
        this.emergencyContact = emergencyContact;
    }
}
