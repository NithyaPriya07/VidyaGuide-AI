package com.vidyaguide.repository;

import com.vidyaguide.entity.CareerGoal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CareerGoalRepository extends JpaRepository<CareerGoal, Long> {
    List<CareerGoal> findByUserIdOrderByIsActiveDescUpdatedAtDesc(Long userId);
    Optional<CareerGoal> findFirstByUserIdAndIsActiveTrueOrderByUpdatedAtDesc(Long userId);
}
