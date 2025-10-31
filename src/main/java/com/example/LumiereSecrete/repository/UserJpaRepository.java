package com.example.LumiereSecrete.repository;

import com.example.LumiereSecrete.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

// Этот репозиторий будет использоваться сервисами, связанными с безопасностью
public interface UserJpaRepository extends JpaRepository<User, Long> {

    // ✅ Критический метод для Spring Security: загрузка пользователя по логину (email)
    Optional<User> findByEmail(String email);
}