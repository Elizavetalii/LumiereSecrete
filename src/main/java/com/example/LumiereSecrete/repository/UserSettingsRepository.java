package com.example.LumiereSecrete.repository;

import com.example.LumiereSecrete.model.UserSettings;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserSettingsRepository extends JpaRepository<UserSettings, Long> {
    Optional<UserSettings> findByUser_Id(Long userId);
}
