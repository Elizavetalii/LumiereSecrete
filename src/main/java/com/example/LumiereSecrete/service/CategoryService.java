package com.example.LumiereSecrete.service;

import java.util.List;
import java.util.Map;

public interface CategoryService {
    List<Map<String, Object>> findAll(String search, String sortBy, String sortDir);
    Map<String, Object> findById(Integer id);
    String save(Integer id, String name); // Возвращает ошибку, если есть
    void delete(Integer id);
    String deleteMultiple(List<Integer> ids); // Возвращает ошибку, если есть
    String getRedirectUrl(String search, String sortBy, String sortDir);
    Map<String, Object> getNewForm();
}
