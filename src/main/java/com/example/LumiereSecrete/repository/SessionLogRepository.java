package com.example.LumiereSecrete.repository;

import com.example.LumiereSecrete.model.SessionLog;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SessionLogRepository extends JpaRepository<SessionLog, Long> {
    List<SessionLog> findByUser_Id(Long userId);
}
