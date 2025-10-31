package com.example.LumiereSecrete.repository;

import java.util.List;
import java.util.Map;

public interface ColorRepository {
    List<Map<String, Object>> findAll(String search);
    Map<String, Object> findById(Integer id);
    void save(Integer id, String namecolor, String colorcode);
    void deleteById(Integer id);
    boolean isReferenced(int id);
}
