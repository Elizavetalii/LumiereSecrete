package com.example.LumiereSecrete.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
public class UserRepositoryImpl implements UserRepository {

    private final JdbcTemplate jdbc;

    public UserRepositoryImpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Map<String, Object>> findAll(String search, String sortBy, String sortDir) {
        String sortOrder = sortDir.equalsIgnoreCase("ASC") ? "ASC" : "DESC";
        String validatedSortBy = switch (sortBy.toLowerCase()) {
            case "firstname" -> "firstname";
            case "lastname" -> "lastname";
            case "email" -> "email";
            default -> "userid";
        };

        String sql = "SELECT userid, firstname, lastname, email FROM users";
        List<Object> params = new ArrayList<>();

        if (search != null && !search.isBlank()) {
            sql += " WHERE firstname ILIKE ? OR lastname ILIKE ? OR email ILIKE ?";
            params.add("%" + search + "%");
            params.add("%" + search + "%");
            params.add("%" + search + "%");
        }

        sql += " ORDER BY " + validatedSortBy + " " + sortOrder;
        return jdbc.queryForList(sql, params.toArray());
    }

    @Override
    public Map<String, Object> findById(Integer id) {
        return jdbc.queryForMap("SELECT userid, firstname, lastname, email FROM users WHERE userid=?", id);
    }

    @Override
    public void save(Integer id, String firstname, String lastname, String email, String password) {
        jdbc.update("INSERT INTO users(firstname, lastname, email, password) VALUES (?, ?, ?, ?)",
                firstname, lastname, email, password);
    }

    @Override
    public void updateWithoutPassword(Integer id, String firstname, String lastname, String email) {
        jdbc.update("UPDATE users SET firstname=?, lastname=?, email=? WHERE userid=?",
                firstname, lastname, email, id);
    }

    // В контроллере использовалась логика обновления с паролем:
    public void updateWithPassword(Integer id, String firstname, String lastname, String email, String password) {
        jdbc.update("UPDATE users SET firstname=?, lastname=?, email=?, password=? WHERE userid=?",
                firstname, lastname, email, password, id);
    }


    @Override
    public void deleteById(Integer id) {
        jdbc.update("DELETE FROM users WHERE userid=?", id);
    }

    @Override
    public boolean isEmailUnique(String email, Integer id) {
        String sql = "SELECT COUNT(*) FROM users WHERE email ILIKE ?";
        List<Object> params = new ArrayList<>();
        params.add(email);

        if (id != null) {
            sql += " AND userid != ?";
            params.add(id);
        }
        return jdbc.queryForObject(sql, params.toArray(), Long.class) == 0;
    }

    @Override
    public boolean isReferenced(int id) {
        // Проверяем таблицу заказов И настроек
        Long ordersCount = jdbc.queryForObject(
                "SELECT COUNT(*) FROM orders WHERE userid = ?",
                Long.class, id
        );
        Long settingsCount = jdbc.queryForObject(
                "SELECT COUNT(*) FROM usersettings WHERE userid = ?",
                Long.class, id
        );
        return (ordersCount != null && ordersCount > 0) || (settingsCount != null && settingsCount > 0);
    }
}
