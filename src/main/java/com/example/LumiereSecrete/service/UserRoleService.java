package com.example.LumiereSecrete.service;

import java.util.List;
import java.util.Map;
import org.springframework.dao.EmptyResultDataAccessException;

public interface UserRoleService {
    String getRedirectUrl();
    List<Map<String, Object>> findAll();
    Map<String, Object> findById(Long id) throws EmptyResultDataAccessException;
    void save(Long id, Long userId, Long roleId);
    void delete(Long id) throws IllegalStateException, EmptyResultDataAccessException;
    Map<String, Object> getNewForm();
}
