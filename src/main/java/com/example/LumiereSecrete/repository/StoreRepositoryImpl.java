package com.example.LumiereSecrete.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.dao.EmptyResultDataAccessException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class StoreRepositoryImpl implements StoreRepository {

    private final JdbcTemplate jdbc;

    public StoreRepositoryImpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Map<String, Object>> findAllStoresWithAddress() {
        String sql = """
            SELECT s.storeid, s.name, s.businesshours, s.addressid, a.city, a.street
            FROM stores s
            LEFT JOIN address a ON s.addressid = a.addressid
            ORDER BY s.storeid DESC
        """;
        return jdbc.queryForList(sql);
    }

    @Override
    public List<Map<String, Object>> findAllAddresses() {
        return jdbc.queryForList("SELECT addressid, city, street FROM address");
    }

    @Override
    public Map<String, Object> findById(Integer id) throws EmptyResultDataAccessException {
        try {
            return jdbc.queryForMap(
                    "SELECT storeid, name, addressid, businesshours FROM stores WHERE storeid=?", id);
        } catch (EmptyResultDataAccessException e) {
            throw new EmptyResultDataAccessException("Store with ID " + id + " not found", 1);
        }
    }

    @Override
    public void save(Integer id, String name, Integer addressid, String businesshours) {
        if (id == null) {
            jdbc.update("INSERT INTO stores(name, addressid, businesshours) VALUES (?, ?, ?)",
                    name, addressid, businesshours);
        } else {
            jdbc.update("UPDATE stores SET name=?, addressid=?, businesshours=? WHERE storeid=?",
                    name, addressid, businesshours, id);
        }
    }

    @Override
    public void deleteById(Integer id) {
        jdbc.update("DELETE FROM stores WHERE storeid=?", id);
    }

    @Override
    public boolean isReferenced(int id) {
        Long count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM productvariant WHERE storeid = ?",
                Long.class, id
        );
        return count != null && count > 0;
    }

    @Override
    public Map<String, Object> getNewForm() {
        Map<String, Object> newStoreMap = new HashMap<>();
        newStoreMap.put("storeid", null);
        newStoreMap.put("name", "");
        newStoreMap.put("addressid", null);
        newStoreMap.put("businesshours", "");
        return newStoreMap;
    }
}
