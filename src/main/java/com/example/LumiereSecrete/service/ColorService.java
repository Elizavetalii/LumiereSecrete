package com.example.LumiereSecrete.service;

import java.util.List;
import java.util.Map;

public interface ColorService {
    List<Map<String, Object>> findAll(String search);
    Map<String, Object> findById(Integer id);
    void save(Integer id, String namecolor, String colorcode);
    void delete(Integer id);
    String getRedirectUrl(String search);
    Map<String, Object> getNewForm();
}
