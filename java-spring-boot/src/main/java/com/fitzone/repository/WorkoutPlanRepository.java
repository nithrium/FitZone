package com.fitzone.repository;

import com.fitzone.model.WorkoutPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkoutPlanRepository extends JpaRepository<WorkoutPlan, Long> {
    List<WorkoutPlan> findByTrainerIdOrderByCreatedAtDesc(Long trainerId);
    List<WorkoutPlan> findByMemberIdOrderByCreatedAtDesc(Long memberId);
    Optional<WorkoutPlan> findByIdAndTrainerId(Long id, Long trainerId);
}
