package com.example.LumiereSecrete.service;

import java.util.List;
import java.util.Map;

public interface ProductService {
    List<Map<String, Object>> findAll(String search, String sortBy, String sortDir);
    Map<String, Object> findById(Integer id);
    void save(Integer id, String name, Integer categoryid);
    void delete(int id);
    String getRedirectUrl(String search, String sortBy, String sortDir);
    Map<String, Object> getNewForm();
    List<Map<String, Object>> findAllCategories();

    List<Map<String, Object>> findAllForCatalog();

}
