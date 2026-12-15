package com.fitzone.repository;

import com.fitzone.model.Member;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MemberRepository extends JpaRepository<Member, Long> {
    Optional<Member> findByEmailIgnoreCase(String email);
    List<Member> findAllByOrderByCreatedAtDesc();
    List<Member> findTop5ByOrderByCreatedAtDesc();
    long countByActiveTrue();
}
