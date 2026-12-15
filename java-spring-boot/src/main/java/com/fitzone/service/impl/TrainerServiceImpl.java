package com.fitzone.service.impl;

import com.fitzone.dto.TrainerFormRequest;
import com.fitzone.dto.WorkoutPlanRequest;
import com.fitzone.model.*;
import com.fitzone.repository.*;
import com.fitzone.service.TrainerService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TrainerServiceImpl implements TrainerService {

    private final TrainerRepository trainerRepository;
    private final UserRepository userRepository;
    private final MemberRepository memberRepository;
    private final TrainerAssignmentRepository assignmentRepository;
    private final WorkoutRepository workoutRepository;
    private final WorkoutPlanRepository workoutPlanRepository;
    private final PasswordEncoder passwordEncoder;

    public TrainerServiceImpl(TrainerRepository trainerRepository,
                              UserRepository userRepository,
                              MemberRepository memberRepository,
                              TrainerAssignmentRepository assignmentRepository,
                              WorkoutRepository workoutRepository,
                              WorkoutPlanRepository workoutPlanRepository,
                              PasswordEncoder passwordEncoder) {
        this.trainerRepository = trainerRepository;
        this.userRepository = userRepository;
        this.memberRepository = memberRepository;
        this.assignmentRepository = assignmentRepository;
        this.workoutRepository = workoutRepository;
        this.workoutPlanRepository = workoutPlanRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Trainer> getActiveTrainers() {
        return trainerRepository.findByActiveTrueOrderByFullNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Trainer> getAllTrainers() {
        return trainerRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public Trainer getTrainerById(Long id) {
        return trainerRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Trainer not found with ID: " + id));
    }

    @Override
    public Trainer saveTrainer(TrainerFormRequest request) {
        String normalizedEmail = request.getEmail().trim().toLowerCase();
        Trainer trainer;

        if (request.getId() != null) {
            trainer = getTrainerById(request.getId());
            if (!trainer.getEmail().equalsIgnoreCase(normalizedEmail)
                    && userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
                throw new IllegalArgumentException("Another user already uses this email.");
            }
        } else {
            if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
                throw new IllegalArgumentException("An account with this email already exists.");
            }
            if (request.getPassword() == null || request.getPassword().isBlank() || request.getPassword().length() < 6) {
                throw new IllegalArgumentException("Password must be at least 6 characters for a new trainer.");
            }
            trainer = new Trainer();
        }

        trainer.setFullName(request.getFullName().trim());
        trainer.setEmail(normalizedEmail);
        trainer.setPhone(request.getPhone().trim());
        trainer.setSpecialization(request.getSpecialization().trim());
        trainer.setExperienceYears(request.getExperienceYears());
        trainer.setProfileImageUrl(request.getProfileImageUrl() != null && !request.getProfileImageUrl().isBlank()
                ? request.getProfileImageUrl().trim()
                : "https://images.unsplash.com/photo-1571019614242-c5c5dee9f50b?auto=format&fit=crop&w=600&q=80");
        trainer.setBio(request.getBio() != null ? request.getBio().trim() : null);
        trainer.setActive(request.isActive());

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            trainer.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }

        return trainerRepository.save(trainer);
    }

    @Override
    public void deleteTrainer(Long trainerId) {
        if (!trainerRepository.existsById(trainerId)) {
            throw new IllegalArgumentException("Trainer not found.");
        }
        trainerRepository.deleteById(trainerId);
    }

    @Override
    public TrainerAssignment assignTrainerToMember(Long memberId, Long trainerId, String notes) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found."));
        Trainer trainer = getTrainerById(trainerId);

        // Deactivate previous active assignments for this member
        List<TrainerAssignment> activeAssignments = assignmentRepository.findByMemberIdAndStatus(memberId, "ACTIVE");
        for (TrainerAssignment existing : activeAssignments) {
            existing.setStatus("INACTIVE");
        }
        assignmentRepository.saveAll(activeAssignments);

        TrainerAssignment assignment = new TrainerAssignment();
        assignment.setMember(member);
        assignment.setTrainer(trainer);
        assignment.setAssignedDate(LocalDate.now());
        assignment.setStatus("ACTIVE");
        assignment.setNotes(notes != null ? notes.trim() : "Assigned by Administrator");

        return assignmentRepository.save(assignment);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<TrainerAssignment> getActiveAssignmentForMember(Long memberId) {
        return assignmentRepository.findFirstByMemberIdAndStatusOrderByCreatedAtDesc(memberId, "ACTIVE");
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainerAssignment> getAssignedMembersForTrainer(Long trainerId) {
        return assignmentRepository.findByTrainerIdAndStatusOrderByCreatedAtDesc(trainerId, "ACTIVE");
    }

    @Override
    @Transactional(readOnly = true)
    public List<TrainerAssignment> getAllAssignments() {
        return assignmentRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Workout> getAuthorizedMemberWorkouts(Long trainerId, Long memberId) {
        if (!assignmentRepository.existsByTrainerIdAndMemberIdAndStatus(trainerId, memberId, "ACTIVE")) {
            throw new SecurityException("You are only authorized to view workouts of members assigned to you.");
        }
        return workoutRepository.findByMemberIdOrderByWorkoutDateDescCreatedAtDesc(memberId);
    }

    @Override
    public WorkoutPlan saveWorkoutPlan(Trainer trainer, WorkoutPlanRequest request) {
        if (!assignmentRepository.existsByTrainerIdAndMemberIdAndStatus(trainer.getId(), request.getMemberId(), "ACTIVE")) {
            throw new SecurityException("You can only create workout plans for members assigned to you.");
        }

        Member member = memberRepository.findById(request.getMemberId())
                .orElseThrow(() -> new IllegalArgumentException("Member not found."));

        WorkoutPlan plan;
        if (request.getId() != null) {
            plan = getOwnedWorkoutPlan(request.getId(), trainer.getId());
        } else {
            plan = new WorkoutPlan();
            plan.setTrainer(trainer);
        }

        plan.setMember(member);
        plan.setTitle(request.getTitle().trim());
        plan.setGoal(request.getGoal().trim());
        plan.setDifficultyLevel(request.getDifficultyLevel().trim().toUpperCase());
        plan.setScheduleDetails(request.getScheduleDetails().trim());
        plan.setStatus(request.getStatus() != null ? request.getStatus().trim().toUpperCase() : "ACTIVE");

        return workoutPlanRepository.save(plan);
    }

    @Override
    @Transactional(readOnly = true)
    public WorkoutPlan getOwnedWorkoutPlan(Long planId, Long trainerId) {
        return workoutPlanRepository.findByIdAndTrainerId(planId, trainerId)
                .orElseThrow(() -> new SecurityException("Workout plan not found or access denied."));
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkoutPlan> getWorkoutPlansByTrainer(Long trainerId) {
        return workoutPlanRepository.findByTrainerIdOrderByCreatedAtDesc(trainerId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<WorkoutPlan> getWorkoutPlansForMember(Long memberId) {
        return workoutPlanRepository.findByMemberIdOrderByCreatedAtDesc(memberId);
    }
}
