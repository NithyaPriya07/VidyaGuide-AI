package com.vidyaguide.repository;

import com.vidyaguide.entity.Education;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EducationRepository extends JpaRepository<Education, Long> {
    List<Education> findByUserIdOrderByEndYearDescIdDesc(Long userId);
}
