package com.example.LumiereSecrete.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.dao.EmptyResultDataAccessException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

@Repository
public class ProductRepositoryImpl implements ProductRepository {

    private final JdbcTemplate jdbc;

    public ProductRepositoryImpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Map<String, Object>> findAll(String search, String sortBy, String sortDir) {
        String sortOrder = sortDir.equalsIgnoreCase("ASC") ? "ASC" : "DESC";
        String validatedSortBy = switch (sortBy.toLowerCase()) {
            case "name" -> "p.name";
            case "categoryname" -> "c.name";
            default -> "p.productid";
        };

        String sql = """
             SELECT p.productid, p.name, p.categoryid, c.name AS categoryname
             FROM products p
             LEFT JOIN categories c ON p.categoryid = c.categoryid
        """;

        List<Object> params = new ArrayList<>();

        if (search != null && !search.isBlank()) {
            sql += " WHERE p.name ILIKE ? OR c.name ILIKE ?";
            params.add("%" + search + "%");
            params.add("%" + search + "%");
        }

        sql += " ORDER BY " + validatedSortBy + " " + sortOrder;
        return jdbc.queryForList(sql, params.toArray());
    }

    @Override
    public List<Map<String, Object>> findAllCategories() {
        return jdbc.queryForList("SELECT categoryid, name FROM categories ORDER BY name");
    }

    @Override
    public Map<String, Object> findById(Integer id) throws EmptyResultDataAccessException {
        try {
            return jdbc.queryForMap(
                    "SELECT productid, name, categoryid FROM products WHERE productid = ?", id);
        } catch (EmptyResultDataAccessException e) {
            throw new EmptyResultDataAccessException("Product with ID " + id + " not found", 1);
        }
    }

    @Override
    public void save(Integer id, String name, Integer categoryid) {
        if (id == null) {
            jdbc.update("INSERT INTO products(name, categoryid) VALUES (?, ?)", name, categoryid);
        } else {
            jdbc.update("UPDATE products SET name=?, categoryid=? WHERE productid=?", name, categoryid, id);
        }
    }

    @Override
    public void deleteById(Integer id) {
        jdbc.update("DELETE FROM products WHERE productid = ?", id);
    }

    @Override
    public boolean isReferenced(int id) {
        Long count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM productvariant WHERE productid = ?",
                Long.class, id
        );
        return count != null && count > 0;
    }

    @Override
    public Map<String, Object> getNewForm() {
        Map<String, Object> newProductMap = new HashMap<>();
        newProductMap.put("productid", null);
        newProductMap.put("name", "");
        newProductMap.put("categoryid", null);
        return newProductMap;
    }
}
