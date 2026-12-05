package com.vidyaguide.repository;

import com.vidyaguide.entity.Experience;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExperienceRepository extends JpaRepository<Experience, Long> {
    List<Experience> findByUserIdOrderByIsCurrentDescIdDesc(Long userId);
}
