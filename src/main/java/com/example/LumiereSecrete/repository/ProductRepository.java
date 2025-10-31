package com.example.LumiereSecrete.repository;

import java.util.List;
import java.util.Map;
import org.springframework.dao.EmptyResultDataAccessException;

public interface ProductRepository {
    List<Map<String, Object>> findAll(String search, String sortBy, String sortDir);
    List<Map<String, Object>> findAllCategories(); // Для выпадающего списка
    Map<String, Object> findById(Integer id) throws EmptyResultDataAccessException;
    void save(Integer id, String name, Integer categoryid);
    void deleteById(Integer id);
    boolean isReferenced(int id); // Проверка на ProductVariant
    Map<String, Object> getNewForm();
}
