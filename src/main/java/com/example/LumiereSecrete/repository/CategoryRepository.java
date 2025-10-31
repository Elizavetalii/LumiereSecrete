package com.example.LumiereSecrete.repository;

import java.util.List;
import java.util.Map;

public interface CategoryRepository {
    List<Map<String, Object>> findAll(String search, String sortBy, String sortDir);
    Map<String, Object> findById(Integer id);
    void save(Integer id, String name); // Для INSERT/UPDATE
    void deleteById(Integer id);
    void deleteMultiple(List<Integer> ids);
    boolean isNameUnique(String name, Integer id);
    boolean isReferenced(int id);
}
