package com.example.LumiereSecrete.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.dao.EmptyResultDataAccessException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class SizesRepositoryImpl implements SizesRepository {

    private final JdbcTemplate jdbc;

    public SizesRepositoryImpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Map<String, Object>> findAll() {
        return jdbc.queryForList("SELECT sizeid, size FROM sizes ORDER BY sizeid DESC");
    }

    @Override
    public Map<String, Object> findById(Integer id) {
        try {
            return jdbc.queryForMap(
                    "SELECT sizeid, size FROM sizes WHERE sizeid = ?", id);
        } catch (EmptyResultDataAccessException e) {
            throw new EmptyResultDataAccessException("Size with ID " + id + " not found", 1);
        }
    }

    @Override
    public void save(Integer id, String size) {
        if (id == null) {
            jdbc.update("INSERT INTO sizes(size) VALUES (?)", size);
        } else {
            jdbc.update("UPDATE sizes SET size=? WHERE sizeid=?", size, id);
        }
    }

    @Override
    public void deleteById(Integer id) {
        jdbc.update("DELETE FROM sizes WHERE sizeid = ?", id);
    }

    @Override
    public boolean isReferenced(int id) {
        Long count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM productvariant WHERE sizeid = ?",
                Long.class, id
        );
        return count != null && count > 0;
    }

    @Override
    public Map<String, Object> getNewForm() {
        Map<String, Object> newSizeMap = new HashMap<>();
        newSizeMap.put("sizeid", null);
        newSizeMap.put("size", "");
        return newSizeMap;
    }
}
