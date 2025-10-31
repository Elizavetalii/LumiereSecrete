package com.example.LumiereSecrete.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Repository
public class ColorRepositoryImpl implements ColorRepository {

    private final JdbcTemplate jdbc;

    public ColorRepositoryImpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Map<String, Object>> findAll(String search) {
        String sql = "SELECT gemstoneid, namecolor, colorcode FROM colors ";
        List<Object> params = new ArrayList<>();

        if (search != null && !search.isBlank()) {
            sql += "WHERE namecolor ILIKE ? OR colorcode ILIKE ? ";
            params.add("%" + search + "%");
            params.add("%" + search + "%");
        }

        sql += "ORDER BY gemstoneid DESC";
        return jdbc.queryForList(sql, params.toArray());
    }

    @Override
    public Map<String, Object> findById(Integer id) {
        return jdbc.queryForMap("SELECT gemstoneid, namecolor, colorcode FROM colors WHERE gemstoneid = ?", id);
    }

    @Override
    public void save(Integer id, String namecolor, String colorcode) {
        if (id == null) {
            jdbc.update("INSERT INTO colors(namecolor, colorcode) VALUES (?, ?)", namecolor, colorcode);
        } else {
            jdbc.update("UPDATE colors SET namecolor=?, colorcode=? WHERE gemstoneid=?", namecolor, colorcode, id);
        }
    }

    @Override
    public void deleteById(Integer id) {
        jdbc.update("DELETE FROM colors WHERE gemstoneid = ?", id);
    }

    @Override
    public boolean isReferenced(int id) {
        Long count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM productvariant WHERE colorid = ?",
                Long.class, id
        );
        return count != null && count > 0;
    }
}
