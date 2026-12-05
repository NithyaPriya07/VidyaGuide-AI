package com.vidyaguide.repository;

import com.vidyaguide.entity.ProgressRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProgressRecordRepository extends JpaRepository<ProgressRecord, Long> {
    List<ProgressRecord> findTop30ByUserIdOrderByCreatedAtDesc(Long userId);
}
