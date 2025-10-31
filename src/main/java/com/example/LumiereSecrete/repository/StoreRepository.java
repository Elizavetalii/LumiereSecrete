package com.example.LumiereSecrete.repository;

import java.util.List;
import java.util.Map;
import org.springframework.dao.EmptyResultDataAccessException;

public interface StoreRepository {
    List<Map<String, Object>> findAllStoresWithAddress();
    List<Map<String, Object>> findAllAddresses(); // Для выпадающего списка
    Map<String, Object> findById(Integer id) throws EmptyResultDataAccessException;
    void save(Integer id, String name, Integer addressid, String businesshours);
    void deleteById(Integer id);
    boolean isReferenced(int id);
    Map<String, Object> getNewForm();
}
