package com.fitzone.service.impl;

import com.fitzone.dto.MembershipPlanRequest;
import com.fitzone.model.Member;
import com.fitzone.model.Membership;
import com.fitzone.model.MembershipPlan;
import com.fitzone.repository.MembershipPlanRepository;
import com.fitzone.repository.MembershipRepository;
import com.fitzone.service.MembershipService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class MembershipServiceImpl implements MembershipService {

    private final MembershipPlanRepository planRepository;
    private final MembershipRepository membershipRepository;

    public MembershipServiceImpl(MembershipPlanRepository planRepository,
                                 MembershipRepository membershipRepository) {
        this.planRepository = planRepository;
        this.membershipRepository = membershipRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<MembershipPlan> getActivePlans() {
        return planRepository.findByActiveTrueOrderByPriceAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<MembershipPlan> getAllPlans() {
        return planRepository.findAllByOrderByPriceAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public MembershipPlan getPlanById(Long id) {
        return planRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Membership plan not found."));
    }

    @Override
    public MembershipPlan savePlan(MembershipPlanRequest request) {
        MembershipPlan plan = request.getId() != null
                ? getPlanById(request.getId())
                : new MembershipPlan();

        plan.setName(request.getName().trim().toUpperCase());
        plan.setDescription(request.getDescription().trim());
        plan.setDurationMonths(request.getDurationMonths());
        plan.setPrice(request.getPrice());
        plan.setFeatures(request.getFeatures().trim());
        plan.setPopular(request.isPopular());
        plan.setActive(request.isActive());

        return planRepository.save(plan);
    }

    @Override
    public Membership subscribeMemberToPlan(Member member, Long planId, String paymentMethodNote) {
        refreshExpiredMemberships();
        MembershipPlan plan = getPlanById(planId);
        if (!plan.isActive()) {
            throw new IllegalArgumentException("Selected membership plan is currently unavailable.");
        }

        // Cancel any currently active membership before activating the new one
        membershipRepository.findFirstByMemberIdAndStatusOrderByEndDateDesc(member.getId(), "ACTIVE")
                .ifPresent(existing -> {
                    existing.setStatus("CANCELLED");
                    membershipRepository.save(existing);
                });

        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusMonths(plan.getDurationMonths());

        Membership membership = new Membership();
        membership.setMember(member);
        membership.setPlan(plan);
        membership.setStartDate(startDate);
        membership.setEndDate(endDate);
        membership.setStatus("ACTIVE");
        membership.setAmountPaid(plan.getPrice());
        membership.setPaymentReference("SIM-PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        membership.setPaymentNote(paymentMethodNote != null && !paymentMethodNote.isBlank()
                ? paymentMethodNote.trim()
                : "Simulated college project payment confirmation (no real charge)");

        return membershipRepository.save(membership);
    }

    @Override
    public Optional<Membership> getActiveMembershipForMember(Long memberId) {
        refreshExpiredMemberships();
        return membershipRepository.findFirstByMemberIdAndStatusOrderByEndDateDesc(memberId, "ACTIVE")
                .filter(Membership::isCurrentlyActive);
    }

    @Override
    public List<Membership> getMembershipHistoryForMember(Long memberId) {
        refreshExpiredMemberships();
        return membershipRepository.findByMemberIdOrderByCreatedAtDesc(memberId);
    }

    @Override
    public List<Membership> getAllMemberships() {
        refreshExpiredMemberships();
        return membershipRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    public void refreshExpiredMemberships() {
        List<Membership> expired = membershipRepository.findByStatusAndEndDateBefore("ACTIVE", LocalDate.now());
        if (!expired.isEmpty()) {
            for (Membership m : expired) {
                m.setStatus("EXPIRED");
            }
            membershipRepository.saveAll(expired);
        }
    }
}
