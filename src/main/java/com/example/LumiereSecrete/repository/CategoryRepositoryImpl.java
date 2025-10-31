package com.example.LumiereSecrete.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public class CategoryRepositoryImpl implements CategoryRepository {

    private final JdbcTemplate jdbc;

    public CategoryRepositoryImpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Map<String, Object>> findAll(String search, String sortBy, String sortDir) {
        String sortOrder = sortDir.equalsIgnoreCase("ASC") ? "ASC" : "DESC";
        String validatedSortBy = switch (sortBy.toLowerCase()) {
            case "name" -> "name";
            default -> "categoryid";
        };

        String sql = "SELECT categoryid, name FROM categories ";
        List<Object> params = new ArrayList<>();

        if (search != null && !search.isBlank()) {
            sql += "WHERE name ILIKE ? ";
            params.add("%" + search + "%");
        }

        sql += "ORDER BY " + validatedSortBy + " " + sortOrder;

        return jdbc.queryForList(sql, params.toArray());
    }

    @Override
    public Map<String, Object> findById(Integer id) {
        return jdbc.queryForMap("SELECT categoryid, name FROM categories WHERE categoryid = ?", id);
    }

    @Override
    public void save(Integer id, String name) {
        if (id == null) {
            jdbc.update("INSERT INTO categories (name) VALUES (?)", name);
        } else {
            jdbc.update("UPDATE categories SET name = ? WHERE categoryid = ?", name, id);
        }
    }

    @Override
    public void deleteById(Integer id) {
        jdbc.update("DELETE FROM categories WHERE categoryid = ?", id);
    }

    @Override
    public void deleteMultiple(List<Integer> ids) {
        if (ids != null && !ids.isEmpty()) {
            String inSql = ids.stream().map(id -> "?").collect(Collectors.joining(","));
            jdbc.update("DELETE FROM categories WHERE categoryid IN (" + inSql + ")", ids.toArray());
        }
    }

    @Override
    public boolean isNameUnique(String name, Integer id) {
        String sql = "SELECT COUNT(*) FROM categories WHERE name ILIKE ?";
        List<Object> params = new ArrayList<>();
        params.add(name);

        if (id != null) {
            sql += " AND categoryid != ?";
            params.add(id);
        }
        return jdbc.queryForObject(sql, params.toArray(), Long.class) == 0;
    }

    @Override
    public boolean isReferenced(int id) {
        Long count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM products WHERE categoryid = ?",
                Long.class, id
        );
        return count != null && count > 0;
    }
}
