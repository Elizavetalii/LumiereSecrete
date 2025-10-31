package com.example.LumiereSecrete.service;

import com.example.LumiereSecrete.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.stream.Collectors;

// Класс-обертка, реализующий интерфейс UserDetails
public class CustomUserDetails implements UserDetails {

    private final User user;

    public CustomUserDetails(User user) {
        this.user = user;
    }

    // --- Дополнительные методы для Thymeleaf ---

    // ✅ Позволяет Thymeleaf использовать <span sec:authentication="principal.firstName">
    public String getFirstName() {
        return user.getFirstName();
    }

    // ✅ Позволяет Thymeleaf использовать другие поля сущности
    public String getLastName() {
        return user.getLastName();
    }

    // --- Методы для Spring Security ---

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return user.getRoles().stream()
                // Роли должны иметь префикс "ROLE_"
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getRoleName()))
                .collect(Collectors.toList());
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
