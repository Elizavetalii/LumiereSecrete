package com.example.LumiereSecrete.service;

import com.example.LumiereSecrete.model.User;
import com.example.LumiereSecrete.repository.UserJpaRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// ✅ Импорт CustomUserDetails не нужен, так как он в том же пакете

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserJpaRepository userJpaRepository;

    public CustomUserDetailsService(UserJpaRepository userJpaRepository) {
        this.userJpaRepository = userJpaRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userJpaRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь с email " + email + " не найден."));

        // Возвращаем обертку CustomUserDetails
        return new CustomUserDetails(user);
    }

    // ❌ Метод mapRolesToAuthorities УДАЛЕН, так как логика перенесена в CustomUserDetails!
}
