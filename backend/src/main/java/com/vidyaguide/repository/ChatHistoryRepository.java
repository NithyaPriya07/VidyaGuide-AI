package com.vidyaguide.repository;

import com.vidyaguide.entity.ChatHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChatHistoryRepository extends JpaRepository<ChatHistory, Long> {
    List<ChatHistory> findByUserIdAndSessionIdOrderByCreatedAtAsc(Long userId, String sessionId);
    List<ChatHistory> findTop50ByUserIdOrderByCreatedAtDesc(Long userId);
    void deleteByUserIdAndSessionId(Long userId, String sessionId);
}
