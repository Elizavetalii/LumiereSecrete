package com.example.LumiereSecrete.repository;

import java.util.List;
import java.util.Map;

public interface UserRepository {
    List<Map<String, Object>> findAll(String search, String sortBy, String sortDir);
    Map<String, Object> findById(Integer id);
    void save(Integer id, String firstname, String lastname, String email, String password);


    void updateWithoutPassword(Integer id, String firstname, String lastname, String email);
    void updateWithPassword(Integer id, String firstname, String lastname, String email, String password);

    void deleteById(Integer id);
    boolean isEmailUnique(String email, Integer id);
    boolean isReferenced(int id);
}
