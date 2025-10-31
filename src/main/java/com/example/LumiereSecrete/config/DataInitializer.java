package com.example.LumiereSecrete.config;

import com.example.LumiereSecrete.model.Role;
import com.example.LumiereSecrete.model.User;
import com.example.LumiereSecrete.repository.RoleRepository;
import com.example.LumiereSecrete.repository.UserJpaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional; // <--- НОВЫЙ ИМПОРТ

import java.util.Collections;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserJpaRepository userJpaRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(RoleRepository roleRepository, UserJpaRepository userJpaRepository, PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userJpaRepository = userJpaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional // <--- ДОБАВЛЯЕМ ТРАНЗАКЦИЮ
    public void run(String... args) throws Exception {
        if (userJpaRepository.findByEmail("admin@lumiere.com").isEmpty()) {

            Role adminRole = findOrCreateRole("ADMIN");
            Role managerRole = findOrCreateRole("MANAGER");
            Role userRole = findOrCreateRole("USER");

            String now = String.valueOf(System.currentTimeMillis());

            // 2. Создаем Администратора
            User admin = new User();
            admin.setFirstName("Иван");
            admin.setLastName("Админов");
            admin.setEmail("admin@lumiere.com");
            admin.setPassword(passwordEncoder.encode("pass123"));
            admin.setCreatedAt(now);

            Set<Role> adminRoles = new HashSet<>();
            adminRoles.add(adminRole);
            adminRoles.add(managerRole);
            admin.setRoles(adminRoles);

            userJpaRepository.save(admin);
            System.out.println("Создан пользователь Администратор: admin@lumiere.com / pass123");

            // 3. Создаем Менеджера
            User manager = new User();
            manager.setFirstName("Мария");
            manager.setLastName("Менеджерова");
            manager.setEmail("manager@lumiere.com");
            manager.setPassword(passwordEncoder.encode("pass123"));
            manager.setCreatedAt(now);
            manager.setRoles(Collections.singleton(managerRole));

            userJpaRepository.save(manager);

            // 4. Создаем Обычного пользователя
            User standardUser = new User();
            standardUser.setFirstName("Петр");
            standardUser.setLastName("Пользователь");
            standardUser.setEmail("user@lumiere.com");
            standardUser.setPassword(passwordEncoder.encode("pass123"));
            standardUser.setCreatedAt(now);
            standardUser.setRoles(Collections.singleton(userRole));

            userJpaRepository.save(standardUser);
        }
    }

    // Этот метод не нуждается в @Transactional, так как вызывается из run()
    private Role findOrCreateRole(String roleName) {
        Optional<Role> role = roleRepository.findByRoleName(roleName);
        if (role.isEmpty()) {
            Role newRole = new Role();
            newRole.setRoleName(roleName);
            return roleRepository.save(newRole); // Сохраняем новую роль
        }
        // Возвращаемая найденная роль теперь будет "присоединена" к транзакции run()
        return role.get();
    }
}
