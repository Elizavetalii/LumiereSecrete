package com.example.LumiereSecrete.repository;

import com.example.LumiereSecrete.model.Backup;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface BackupRepository extends JpaRepository<Backup, Long> {
    List<Backup> findByStatus(String status);
}
