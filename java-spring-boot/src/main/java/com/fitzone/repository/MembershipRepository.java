package com.fitzone.repository;

import com.fitzone.model.Membership;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MembershipRepository extends JpaRepository<Membership, Long> {
    List<Membership> findByMemberIdOrderByCreatedAtDesc(Long memberId);
    Optional<Membership> findFirstByMemberIdAndStatusOrderByEndDateDesc(Long memberId, String status);
    List<Membership> findAllByOrderByCreatedAtDesc();
    long countByStatusAndEndDateGreaterThanEqual(String status, LocalDate date);
    long countByStatusOrEndDateBefore(String status, LocalDate date);
    List<Membership> findByStatusAndEndDateBefore(String status, LocalDate date);
}
