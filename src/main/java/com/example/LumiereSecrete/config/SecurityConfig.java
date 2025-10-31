package com.example.LumiereSecrete.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ДОБАВЬТЕ ЭТОТ БИН
    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return new CustomAuthenticationSuccessHandler();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           AuthenticationSuccessHandler successHandler) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Полностью отключаем CSRF для простоты
                .authorizeHttpRequests(auth -> auth
                        // Публичные ресурсы
                        .requestMatchers(
                                "/css/**", "/js/**", "/images/**", "/uploads/**",
                                "/fragments/**",
                                "/register", "/login", "/error", "/403"
                        ).permitAll()

                        // Swagger (для админов и менеджеров)
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html")
                        .hasAnyRole("ADMIN", "MANAGER")

                        // Публичный доступ к каталогу (API)
                        .requestMatchers(HttpMethod.GET, "/api/catalog/**").permitAll()

                        // Корзина — только авторизованным пользователям
                        .requestMatchers("/api/cart/**").hasAnyRole("USER", "MANAGER", "ADMIN")

                        // Категории, товары, размеры и т.д. — только MANAGER или ADMIN
                        .requestMatchers("/api/categories/**", "/api/products/**", "/api/sizes/**", "/api/colors/**")
                        .hasAnyRole("MANAGER", "ADMIN")

                        // Веб-страницы
                        .requestMatchers("/catalog/**", "/cart/**")
                        .hasAnyRole("USER", "MANAGER", "ADMIN")

                        .requestMatchers("/dashboard/**")
                        .hasAnyRole("ADMIN", "MANAGER")

                        .requestMatchers("/categories/**", "/products/**", "/colors/**", "/sizes/**", "/variants/**")
                        .hasRole("MANAGER")

                        .requestMatchers("/admin/**", "/users/**", "/userroles/**", "/stores/**", "/addresses/**")
                        .hasRole("ADMIN")

                        // Все остальные API — для ADMIN и MANAGER
                        .requestMatchers(HttpMethod.POST, "/api/**").hasAnyRole("ADMIN", "MANAGER")
                        .requestMatchers(HttpMethod.PUT, "/api/**").hasAnyRole("ADMIN", "MANAGER")
                        .requestMatchers(HttpMethod.PATCH, "/api/**").hasAnyRole("ADMIN", "MANAGER")
                        .requestMatchers(HttpMethod.DELETE, "/api/**").hasAnyRole("ADMIN", "MANAGER")

                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .successHandler(successHandler) // Теперь этот бин будет найден
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutRequestMatcher(new AntPathRequestMatcher("/logout", "GET"))
                        .logoutSuccessUrl("/login?logout")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex.accessDeniedPage("/403"));

        return http.build();
    }
}

// УБЕДИТЕСЬ, ЧТО ЭТОТ КЛАСС В ТОМ ЖЕ ФАЙЛЕ ИЛИ В ОТДЕЛЬНОМ
class CustomAuthenticationSuccessHandler implements AuthenticationSuccessHandler {
    @Override
    public void onAuthenticationSuccess(
            jakarta.servlet.http.HttpServletRequest request,
            jakarta.servlet.http.HttpServletResponse response,
            org.springframework.security.core.Authentication authentication)
            throws java.io.IOException {

        var authorities = authentication.getAuthorities();
        String redirectUrl = "/";

        if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            redirectUrl = "/dashboard";
        } else if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"))) {
            redirectUrl = "/dashboard";
        } else if (authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER"))) {
            redirectUrl = "/catalog";
        }

        System.out.println("✅ Login success: " + authentication.getName() + " → " + redirectUrl);
        response.sendRedirect(redirectUrl);
    }
}