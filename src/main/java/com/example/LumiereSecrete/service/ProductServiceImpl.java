package com.example.LumiereSecrete.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.dao.EmptyResultDataAccessException;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
public class ProductServiceImpl implements ProductService {

    private final JdbcTemplate jdbcTemplate;

    public ProductServiceImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Map<String, Object>> findAllForCatalog() {
        String sql = """
        SELECT
            pv.productvariantid,
            p.name AS productname,
            pv.price,
            pv.photo,
            pv.description
        FROM productvariant pv
        JOIN products p ON pv.productid = p.productid
        ORDER BY p.productid ASC
    """;
        return jdbcTemplate.queryForList(sql);
    }


    @Override
    public List<Map<String, Object>> findAll(String search, String sortBy, String sortDir) {
        String sql = """
            SELECT p.productid, p.name, c.name AS categoryname
            FROM products p
            LEFT JOIN categories c ON p.categoryid = c.categoryid
            """ + (search != null && !search.isBlank() ? " WHERE p.name ILIKE ?" : "") +
                " ORDER BY " + sortBy + " " + sortDir;

        return (search != null && !search.isBlank())
                ? jdbcTemplate.queryForList(sql, "%" + search + "%")
                : jdbcTemplate.queryForList(sql);
    }

    @Override
    public Map<String, Object> findById(Integer id) {
        String sql = """
            SELECT p.productid, p.name, p.categoryid, c.name AS categoryname
            FROM products p
            LEFT JOIN categories c ON p.categoryid = c.categoryid
            WHERE p.productid = ?
        """;
        try {
            return jdbcTemplate.queryForMap(sql, id);
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }

    @Override
    public void save(Integer id, String name, Integer categoryid) {
        if (id == null) {
            jdbcTemplate.update(
                    "INSERT INTO products (name, categoryid) VALUES (?, ?)",
                    name, categoryid
            );
        } else {
            jdbcTemplate.update(
                    "UPDATE products SET name = ?, categoryid = ? WHERE productid = ?",
                    name, categoryid, id
            );
        }
    }

    @Override
    public void delete(int id) {
        jdbcTemplate.update("DELETE FROM products WHERE productid = ?", id);
    }

    @Override
    public String getRedirectUrl(String search, String sortBy, String sortDir) {
        StringBuilder url = new StringBuilder("redirect:/products?");
        if (search != null && !search.isBlank()) {
            url.append("search=").append(search).append("&");
        }
        url.append("sortBy=").append(sortBy).append("&");
        url.append("sortDir=").append(sortDir);
        return url.toString();
    }

    @Override
    public Map<String, Object> getNewForm() {
        Map<String, Object> product = new HashMap<>();
        product.put("productid", null);
        product.put("name", "");
        product.put("categoryid", null);
        return product;
    }

    @Override
    public List<Map<String, Object>> findAllCategories() {
        return jdbcTemplate.queryForList("SELECT categoryid, name FROM categories ORDER BY name");
    }
}
