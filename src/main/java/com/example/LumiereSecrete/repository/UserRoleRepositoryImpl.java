package com.example.LumiereSecrete.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.dao.EmptyResultDataAccessException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Repository
public class UserRoleRepositoryImpl implements UserRoleRepository {

    private final JdbcTemplate jdbc;

    public UserRoleRepositoryImpl(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Map<String, Object>> findAll() {
        return jdbc.queryForList("""
        SELECT ur.userroleid,
               u.email AS useremail,
               r.rolename AS rolename
        FROM userrole ur
        JOIN users u ON ur.userid = u.userid
        JOIN roles r ON ur.roleid = r.roleid
        ORDER BY ur.userroleid DESC
    """);
    }

    @Override
    public Map<String, Object> findById(Long id) {
        try {
            return jdbc.queryForMap("""
            SELECT ur.userroleid,
                   ur.userid,
                   ur.roleid,
                   u.email AS useremail,
                   r.rolename AS rolename
            FROM userrole ur
            JOIN users u ON ur.userid = u.userid
            JOIN roles r ON ur.roleid = r.roleid
            WHERE ur.userroleid = ?
        """, id);
        } catch (EmptyResultDataAccessException e) {
            throw new EmptyResultDataAccessException("UserRole с ID " + id + " не найден", 1);
        }
    }


    @Override
    public void save(Long id, Long userId, Long roleId) {
        if (id == null) {
            jdbc.update("INSERT INTO userrole (userid, roleid) VALUES (?, ?)", userId, roleId);
        } else {
            jdbc.update("UPDATE userrole SET userid = ?, roleid = ? WHERE userroleid = ?", userId, roleId, id);
        }
    }

    @Override
    public void deleteById(Long id) {
        jdbc.update("DELETE FROM userrole WHERE userroleid = ?", id);
    }

    @Override
    public boolean isReferenced(Long id) {
        Long count = jdbc.queryForObject("SELECT COUNT(*) FROM userrole WHERE userroleid = ?", Long.class, id);
        return count != null && count > 0;
    }

    @Override
    public Map<String, Object> getNewForm() {
        Map<String, Object> map = new HashMap<>();
        map.put("userroleid", null);
        map.put("userid", null);
        map.put("roleid", null);
        return map;
    }
}
