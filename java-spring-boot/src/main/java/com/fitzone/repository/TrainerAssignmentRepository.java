package com.fitzone.repository;

import com.fitzone.model.TrainerAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TrainerAssignmentRepository extends JpaRepository<TrainerAssignment, Long> {
    Optional<TrainerAssignment> findFirstByMemberIdAndStatusOrderByCreatedAtDesc(Long memberId, String status);
    List<TrainerAssignment> findByTrainerIdAndStatusOrderByCreatedAtDesc(Long trainerId, String status);
    List<TrainerAssignment> findByMemberIdAndStatus(Long memberId, String status);
    List<TrainerAssignment> findAllByOrderByCreatedAtDesc();
    boolean existsByTrainerIdAndMemberIdAndStatus(Long trainerId, Long memberId, String status);
}
