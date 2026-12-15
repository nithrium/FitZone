package com.fitzone.repository;

import com.fitzone.model.Trainer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TrainerRepository extends JpaRepository<Trainer, Long> {
    List<Trainer> findByActiveTrueOrderByFullNameAsc();
    List<Trainer> findAllByOrderByCreatedAtDesc();
}
