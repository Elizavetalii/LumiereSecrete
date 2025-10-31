package com.example.LumiereSecrete.repository;

import java.util.List;
import java.util.Map;

public interface UserRoleRepository {
    List<Map<String, Object>> findAll();
    Map<String, Object> findById(Long id);
    void save(Long id, Long userId, Long roleId);
    void deleteById(Long id);
    boolean isReferenced(Long id);
    Map<String, Object> getNewForm();
}
