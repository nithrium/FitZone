package com.fitzone.service.impl;

import com.fitzone.dto.AdminMemberFormRequest;
import com.fitzone.dto.MemberProfileRequest;
import com.fitzone.dto.RegistrationRequest;
import com.fitzone.model.Member;
import com.fitzone.model.User;
import com.fitzone.repository.MemberRepository;
import com.fitzone.repository.UserRepository;
import com.fitzone.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepository,
                           MemberRepository memberRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Member registerMember(RegistrationRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("An account with this email already exists.");
        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match.");
        }

        Member member = new Member();
        member.setFullName(request.getFullName().trim());
        member.setEmail(normalizedEmail);
        member.setPhone(request.getPhone().trim());
        member.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        member.setMembershipNumber(generateMembershipNumber());
        member.setActive(true);

        return memberRepository.save(member);
    }

    @Override
    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + email));
    }

    @Override
    @Transactional(readOnly = true)
    public Member findMemberById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Member not found with ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Member> findAllMembers() {
        return memberRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    public Member updateMemberProfile(Long memberId, MemberProfileRequest request) {
        Member member = findMemberById(memberId);
        member.setFullName(request.getFullName().trim());
        member.setPhone(request.getPhone().trim());
        member.setEmergencyContact(request.getEmergencyContact() != null ? request.getEmergencyContact().trim() : null);
        return memberRepository.save(member);
    }

    @Override
    public Member saveMemberByAdmin(AdminMemberFormRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        Member member;

        if (request.getId() != null) {
            member = findMemberById(request.getId());
            if (!member.getEmail().equalsIgnoreCase(normalizedEmail)
                    && userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
                throw new IllegalArgumentException("Another account already uses this email.");
            }
        } else {
            if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
                throw new IllegalArgumentException("An account with this email already exists.");
            }
            if (request.getPassword() == null || request.getPassword().isBlank() || request.getPassword().length() < 6) {
                throw new IllegalArgumentException("Password must be at least 6 characters for a new member.");
            }
            member = new Member();
            member.setMembershipNumber(generateMembershipNumber());
        }

        member.setFullName(request.getFullName().trim());
        member.setEmail(normalizedEmail);
        member.setPhone(request.getPhone().trim());
        member.setEmergencyContact(request.getEmergencyContact());
        member.setActive(request.isActive());

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            member.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }

        return memberRepository.save(member);
    }

    @Override
    public void deleteMemberById(Long memberId) {
        if (!memberRepository.existsById(memberId)) {
            throw new IllegalArgumentException("Member not found.");
        }
        memberRepository.deleteById(memberId);
    }

    private String generateMembershipNumber() {
        return "FZ-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
