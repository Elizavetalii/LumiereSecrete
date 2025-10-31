package com.example.LumiereSecrete.service;

import java.util.List;
import java.util.Map;
import org.springframework.dao.EmptyResultDataAccessException;

public interface StoreService {
    String getRedirectUrl();
    List<Map<String, Object>> findAllStoresWithAddress();
    List<Map<String, Object>> findAllAddresses();
    Map<String, Object> findById(Integer id) throws EmptyResultDataAccessException;
    void save(Integer id, String name, Integer addressid, String businesshours);
    void delete(Integer id) throws IllegalStateException, EmptyResultDataAccessException;
    Map<String, Object> getNewForm();
}
