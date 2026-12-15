package com.fitzone.service.impl;

import com.fitzone.dto.WorkoutRequest;
import com.fitzone.model.Exercise;
import com.fitzone.model.Member;
import com.fitzone.model.Workout;
import com.fitzone.repository.ExerciseRepository;
import com.fitzone.repository.WorkoutRepository;
import com.fitzone.service.WorkoutService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
@Transactional
public class WorkoutServiceImpl implements WorkoutService {

    private final WorkoutRepository workoutRepository;
    private final ExerciseRepository exerciseRepository;

    public WorkoutServiceImpl(WorkoutRepository workoutRepository,
                              ExerciseRepository exerciseRepository) {
        this.workoutRepository = workoutRepository;
        this.exerciseRepository = exerciseRepository;
    }

    @Override
    public Workout saveWorkout(Member member, WorkoutRequest request) {
        Workout workout;
        if (request.getId() != null) {
            // Ownership check: throws if workout does not belong to member
            workout = getOwnedWorkout(request.getId(), member.getId());
        } else {
            workout = new Workout();
            workout.setMember(member);
        }

        if (request.getExerciseId() != null) {
            Exercise exercise = exerciseRepository.findById(request.getExerciseId()).orElse(null);
            workout.setExercise(exercise);
            if (exercise != null && (request.getExerciseName() == null || request.getExerciseName().isBlank())) {
                workout.setExerciseName(exercise.getName());
            } else {
                workout.setExerciseName(request.getExerciseName().trim());
            }
        } else {
            workout.setExercise(exerciseRepository.findByNameIgnoreCase(request.getExerciseName().trim()).orElse(null));
            workout.setExerciseName(request.getExerciseName().trim());
        }

        workout.setWeightKg(request.getWeightKg());
        workout.setSets(request.getSets());
        workout.setReps(request.getReps());
        workout.setWorkoutDate(request.getWorkoutDate());
        workout.setNotes(request.getNotes() != null ? request.getNotes().trim() : null);

        return workoutRepository.save(workout);
    }

    @Override
    @Transactional(readOnly = true)
    public Workout getOwnedWorkout(Long workoutId, Long memberId) {
        return workoutRepository.findByIdAndMemberId(workoutId, memberId)
                .orElseThrow(() -> new SecurityException("Workout record not found or access denied."));
    }

    @Override
    public void deleteOwnedWorkout(Long workoutId, Long memberId) {
        Workout owned = getOwnedWorkout(workoutId, memberId);
        workoutRepository.delete(owned);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Workout> getMemberWorkouts(Long memberId) {
        return workoutRepository.findByMemberIdOrderByWorkoutDateDescCreatedAtDesc(memberId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Workout> getRecentMemberWorkouts(Long memberId) {
        return workoutRepository.findTop5ByMemberIdOrderByWorkoutDateDescCreatedAtDesc(memberId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Workout> getAllRecentWorkouts() {
        return workoutRepository.findTop10ByOrderByWorkoutDateDescCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Exercise> getAllExercises() {
        return exerciseRepository.findAllByOrderByNameAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal getTotalVolumeForMember(Long memberId) {
        return getMemberWorkouts(memberId).stream()
                .map(Workout::getTotalVolume)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getWorkoutChartData(Long memberId) {
        List<Workout> workouts = getMemberWorkouts(memberId);
        // Aggregate volume by date (chronological for chart)
        Map<String, BigDecimal> volumeByDate = new LinkedHashMap<>();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM dd");

        List<Workout> chronological = new ArrayList<>(workouts);
        Collections.reverse(chronological);

        for (Workout w : chronological) {
            String label = w.getWorkoutDate().format(fmt);
            volumeByDate.merge(label, w.getTotalVolume(), BigDecimal::add);
        }

        Map<String, Object> chartData = new HashMap<>();
        chartData.put("labels", new ArrayList<>(volumeByDate.keySet()));
        chartData.put("volumes", new ArrayList<>(volumeByDate.values()));
        return chartData;
    }
}
