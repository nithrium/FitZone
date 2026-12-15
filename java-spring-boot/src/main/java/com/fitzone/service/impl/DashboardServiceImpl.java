package com.fitzone.service.impl;

import com.fitzone.model.Membership;
import com.fitzone.model.TrainerAssignment;
import com.fitzone.model.Workout;
import com.fitzone.repository.*;
import com.fitzone.service.DashboardService;
import com.fitzone.service.MembershipService;
import com.fitzone.service.TrainerService;
import com.fitzone.service.WorkoutService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class DashboardServiceImpl implements DashboardService {

    private final MemberRepository memberRepository;
    private final TrainerRepository trainerRepository;
    private final MembershipRepository membershipRepository;
    private final WorkoutRepository workoutRepository;
    private final MembershipService membershipService;
    private final WorkoutService workoutService;
    private final TrainerService trainerService;

    public DashboardServiceImpl(MemberRepository memberRepository,
                                TrainerRepository trainerRepository,
                                MembershipRepository membershipRepository,
                                WorkoutRepository workoutRepository,
                                MembershipService membershipService,
                                WorkoutService workoutService,
                                TrainerService trainerService) {
        this.memberRepository = memberRepository;
        this.trainerRepository = trainerRepository;
        this.membershipRepository = membershipRepository;
        this.workoutRepository = workoutRepository;
        this.membershipService = membershipService;
        this.workoutService = workoutService;
        this.trainerService = trainerService;
    }

    @Override
    public Map<String, Object> getAdminDashboardStats() {
        membershipService.refreshExpiredMemberships();

        long totalMembers = memberRepository.count();
        long totalTrainers = trainerRepository.count();
        long activeMemberships = membershipRepository.countByStatusAndEndDateGreaterThanEqual("ACTIVE", LocalDate.now());
        long expiredMemberships = membershipRepository.countByStatusOrEndDateBefore("EXPIRED", LocalDate.now());

        List<Membership> allMemberships = membershipRepository.findAllByOrderByCreatedAtDesc();
        Map<String, Long> planDistribution = allMemberships.stream()
                .collect(Collectors.groupingBy(m -> m.getPlan().getName(), Collectors.counting()));

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalMembers", totalMembers);
        stats.put("totalTrainers", totalTrainers);
        stats.put("activeMemberships", activeMemberships);
        stats.put("expiredMemberships", expiredMemberships);
        stats.put("recentMembers", memberRepository.findTop5ByOrderByCreatedAtDesc());
        stats.put("recentWorkouts", workoutRepository.findTop10ByOrderByWorkoutDateDescCreatedAtDesc());
        stats.put("planLabels", planDistribution.keySet());
        stats.put("planCounts", planDistribution.values());
        return stats;
    }

    @Override
    public Map<String, Object> getMemberDashboardStats(Long memberId) {
        List<Workout> allWorkouts = workoutService.getMemberWorkouts(memberId);
        BigDecimal totalVolume = workoutService.getTotalVolumeForMember(memberId);

        Map<String, Object> stats = new HashMap<>();
        stats.put("activeMembership", membershipService.getActiveMembershipForMember(memberId).orElse(null));
        stats.put("assignedTrainer", trainerService.getActiveAssignmentForMember(memberId)
                .map(TrainerAssignment::getTrainer).orElse(null));
        stats.put("totalWorkouts", allWorkouts.size());
        stats.put("totalVolume", totalVolume);
        stats.put("recentWorkouts", workoutService.getRecentMemberWorkouts(memberId));
        stats.put("workoutPlans", trainerService.getWorkoutPlansForMember(memberId));
        stats.put("chartData", workoutService.getWorkoutChartData(memberId));
        return stats;
    }

    @Override
    public Map<String, Object> getTrainerDashboardStats(Long trainerId) {
        List<TrainerAssignment> assignments = trainerService.getAssignedMembersForTrainer(trainerId);
        List<Long> memberIds = assignments.stream()
                .map(a -> a.getMember().getId())
                .toList();

        List<Workout> memberWorkouts = memberIds.isEmpty()
                ? List.of()
                : workoutRepository.findByMemberIdInOrderByWorkoutDateDescCreatedAtDesc(memberIds);

        Map<String, Object> stats = new HashMap<>();
        stats.put("assignedCount", assignments.size());
        stats.put("assignments", assignments);
        stats.put("workoutPlans", trainerService.getWorkoutPlansByTrainer(trainerId));
        stats.put("recentMemberWorkouts", memberWorkouts.stream().limit(10).toList());
        return stats;
    }
}
