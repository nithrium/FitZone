package com.fitzone.service;

import com.fitzone.dto.WorkoutRequest;
import com.fitzone.model.Exercise;
import com.fitzone.model.Member;
import com.fitzone.model.Workout;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface WorkoutService {
    Workout saveWorkout(Member member, WorkoutRequest request);
    Workout getOwnedWorkout(Long workoutId, Long memberId);
    void deleteOwnedWorkout(Long workoutId, Long memberId);
    List<Workout> getMemberWorkouts(Long memberId);
    List<Workout> getRecentMemberWorkouts(Long memberId);
    List<Workout> getAllRecentWorkouts();
    List<Exercise> getAllExercises();
    BigDecimal getTotalVolumeForMember(Long memberId);
    Map<String, Object> getWorkoutChartData(Long memberId);
}
