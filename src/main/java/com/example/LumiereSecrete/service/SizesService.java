package com.example.LumiereSecrete.service;

import java.util.List;
import java.util.Map;
import org.springframework.dao.EmptyResultDataAccessException;

public interface SizesService {
    String getRedirectUrl();
    List<Map<String, Object>> findAll();
    Map<String, Object> findById(Integer id) throws EmptyResultDataAccessException;
    void save(Integer id, String size);
    void delete(Integer id) throws IllegalStateException, EmptyResultDataAccessException;
    Map<String, Object> getNewForm();
}
