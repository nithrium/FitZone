package com.fitzone.service;

import com.fitzone.dto.TrainerFormRequest;
import com.fitzone.dto.WorkoutPlanRequest;
import com.fitzone.model.*;

import java.util.List;
import java.util.Optional;

public interface TrainerService {
    List<Trainer> getActiveTrainers();
    List<Trainer> getAllTrainers();
    Trainer getTrainerById(Long id);
    Trainer saveTrainer(TrainerFormRequest request);
    void deleteTrainer(Long trainerId);

    TrainerAssignment assignTrainerToMember(Long memberId, Long trainerId, String notes);
    Optional<TrainerAssignment> getActiveAssignmentForMember(Long memberId);
    List<TrainerAssignment> getAssignedMembersForTrainer(Long trainerId);
    List<TrainerAssignment> getAllAssignments();

    List<Workout> getAuthorizedMemberWorkouts(Long trainerId, Long memberId);
    WorkoutPlan saveWorkoutPlan(Trainer trainer, WorkoutPlanRequest request);
    WorkoutPlan getOwnedWorkoutPlan(Long planId, Long trainerId);
    List<WorkoutPlan> getWorkoutPlansByTrainer(Long trainerId);
    List<WorkoutPlan> getWorkoutPlansForMember(Long memberId);
}
