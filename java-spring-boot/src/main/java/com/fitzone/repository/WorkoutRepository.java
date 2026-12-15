package com.fitzone.repository;

import com.fitzone.model.Workout;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WorkoutRepository extends JpaRepository<Workout, Long> {
    List<Workout> findByMemberIdOrderByWorkoutDateDescCreatedAtDesc(Long memberId);
    List<Workout> findTop5ByMemberIdOrderByWorkoutDateDescCreatedAtDesc(Long memberId);
    Optional<Workout> findByIdAndMemberId(Long id, Long memberId);
    List<Workout> findTop10ByOrderByWorkoutDateDescCreatedAtDesc();
    List<Workout> findByMemberIdInOrderByWorkoutDateDescCreatedAtDesc(List<Long> memberIds);
}
