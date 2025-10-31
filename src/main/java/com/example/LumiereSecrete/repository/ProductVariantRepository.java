package com.example.LumiereSecrete.repository;

import com.example.LumiereSecrete.controller.ProductVariantController.VariantForm;
import org.springframework.dao.EmptyResultDataAccessException;

import java.util.List;
import java.util.Map;

public interface ProductVariantRepository {
    List<Map<String, Object>> findAll(String search, String sortBy, String sortDir);
    VariantForm findById(Integer id) throws EmptyResultDataAccessException;
    void save(VariantForm form);
    void deleteById(Integer id);
    void deleteMultiple(List<Integer> ids);

    // Вспомогательные методы для загрузки форм
    List<Map<String, Object>> findAllProducts();
    List<Map<String, Object>> findAllColors();
    List<Map<String, Object>> findAllSizes();
    List<Map<String, Object>> findAllStores();
    VariantForm getNewForm();
}
