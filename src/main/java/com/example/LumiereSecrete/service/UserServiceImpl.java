package com.example.LumiereSecrete.service;

import com.example.LumiereSecrete.dto.UserRegistrationDto;
import com.example.LumiereSecrete.model.Role;
import com.example.LumiereSecrete.model.User;
import com.example.LumiereSecrete.repository.RoleRepository;
import com.example.LumiereSecrete.repository.UserJpaRepository; // JPA для Security
import com.example.LumiereSecrete.repository.UserRepository; // JDBC для админки
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepositoryJdbc;
    private final UserJpaRepository userRepositoryJpa;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(UserRepository userRepositoryJdbc, UserJpaRepository userRepositoryJpa,
                           RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
        this.userRepositoryJdbc = userRepositoryJdbc;
        this.userRepositoryJpa = userRepositoryJpa;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }


    @Override
    public User findByEmail(String email) {
        return userRepositoryJpa.findByEmail(email).orElse(null);
    }


    @Override
    public void save(UserRegistrationDto registrationDto) {
        User user = new User();
        user.setFirstName(registrationDto.getFirstName());
        user.setLastName(registrationDto.getLastName());
        user.setEmail(registrationDto.getEmail());

        user.setPassword(passwordEncoder.encode(registrationDto.getPassword()));

        Role userRole = roleRepository.findByRoleName("USER")
                .orElseGet(() -> {
                    Role newRole = new Role();
                    newRole.setRoleName("USER");
                    return roleRepository.save(newRole);
                });

        user.setRoles(Collections.singleton(userRole));
        userRepositoryJpa.save(user);
    }

    @Override
    public List<Map<String, Object>> findAll(String search, String sortBy, String sortDir) {
        return userRepositoryJdbc.findAll(search, sortBy, sortDir);
    }

    @Override
    public Map<String, Object> findById(Integer id) {
        return userRepositoryJdbc.findById(id);
    }

    @Override
    public void delete(Integer id) {
        if (userRepositoryJdbc.isReferenced(id)) {
            throw new IllegalStateException("Ошибка: Пользователь ID " + id +
                    " имеет связанные заказы или настройки и не может быть удален.");
        }
        userRepositoryJdbc.deleteById(id);
    }

    @Override
    public String getRedirectUrl(String search, String sortBy, String sortDir) {
        return "redirect:/users";
    }

    @Override
    public Map<String, Object> getNewForm() {
        return Map.of("firstname", "", "lastname", "", "email", "");
    }


    @Override
    public void save(Integer id, String firstname, String lastname, String email, String password) {
        String encodedPassword = passwordEncoder.encode(password);
        userRepositoryJdbc.save(id, firstname, lastname, email, encodedPassword);
    }

    @Override
    public void updateWithoutPassword(Integer id, String firstname, String lastname, String email) {
        userRepositoryJdbc.updateWithoutPassword(id, firstname, lastname, email);
    }

    @Override
    public void updateWithPassword(Integer id, String firstname, String lastname, String email, String password) {
        String encodedPassword = passwordEncoder.encode(password);
        userRepositoryJdbc.updateWithPassword(id, firstname, lastname, email, encodedPassword);
    }
}
