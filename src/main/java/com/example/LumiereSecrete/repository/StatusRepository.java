package com.example.LumiereSecrete.repository;

import com.example.LumiereSecrete.model.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface StatusRepository extends JpaRepository<Status, Long> {
    Optional<Status> findByNameStatus(String nameStatus);
}
