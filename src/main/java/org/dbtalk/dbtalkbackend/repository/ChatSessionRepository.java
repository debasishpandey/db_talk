package org.dbtalk.dbtalkbackend.repository;

import org.dbtalk.dbtalkbackend.entity.ChatSession;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChatSessionRepository extends JpaRepository<ChatSession, Long> {
}
