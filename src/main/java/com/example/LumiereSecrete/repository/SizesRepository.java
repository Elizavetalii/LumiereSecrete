package com.example.LumiereSecrete.repository;

import java.util.List;
import java.util.Map;
import com.example.LumiereSecrete.model.Size; // Предполагаем наличие модели Size

public interface SizesRepository {
    List<Map<String, Object>> findAll();
    Map<String, Object> findById(Integer id);
    void save(Integer id, String size);
    void deleteById(Integer id);
    boolean isReferenced(int id);
    Map<String, Object> getNewForm();
}
