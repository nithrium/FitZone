package com.fitzone.service;

import com.fitzone.dto.MembershipPlanRequest;
import com.fitzone.model.Member;
import com.fitzone.model.Membership;
import com.fitzone.model.MembershipPlan;

import java.util.List;
import java.util.Optional;

public interface MembershipService {
    List<MembershipPlan> getActivePlans();
    List<MembershipPlan> getAllPlans();
    MembershipPlan getPlanById(Long id);
    MembershipPlan savePlan(MembershipPlanRequest request);
    Membership subscribeMemberToPlan(Member member, Long planId, String paymentMethodNote);
    Optional<Membership> getActiveMembershipForMember(Long memberId);
    List<Membership> getMembershipHistoryForMember(Long memberId);
    List<Membership> getAllMemberships();
    void refreshExpiredMemberships();
}
