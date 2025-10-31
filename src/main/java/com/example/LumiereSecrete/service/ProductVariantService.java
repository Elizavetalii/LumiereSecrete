package com.example.LumiereSecrete.service;

import com.example.LumiereSecrete.controller.ProductVariantController.VariantForm;
import org.springframework.dao.EmptyResultDataAccessException;

import java.util.List;
import java.util.Map;

public interface ProductVariantService {
    String getRedirectUrl(String search, String sortBy, String sortDir);
    List<Map<String, Object>> findAll(String search, String sortBy, String sortDir);
    VariantForm findById(Integer id) throws EmptyResultDataAccessException;
    void save(VariantForm form);
    void delete(Integer id, String search, String sortBy, String sortDir) throws IllegalStateException, EmptyResultDataAccessException;
    void deleteMultiple(List<Integer> ids, String search, String sortBy, String sortDir) throws IllegalStateException;

    List<Map<String, Object>> findAllProducts();
    List<Map<String, Object>> findAllColors();
    List<Map<String, Object>> findAllSizes();
    List<Map<String, Object>> findAllStores();
    VariantForm getNewForm();
}
