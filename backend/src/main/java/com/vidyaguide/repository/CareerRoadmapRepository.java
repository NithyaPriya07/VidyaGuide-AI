package com.vidyaguide.repository;

import com.vidyaguide.entity.CareerRoadmap;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CareerRoadmapRepository extends JpaRepository<CareerRoadmap, Long> {
    List<CareerRoadmap> findByUserIdOrderByIsActiveDescUpdatedAtDesc(Long userId);
    Optional<CareerRoadmap> findFirstByUserIdAndIsActiveTrueOrderByUpdatedAtDesc(Long userId);
}
