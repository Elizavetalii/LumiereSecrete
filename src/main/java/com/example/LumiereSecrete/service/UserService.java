package com.example.LumiereSecrete.service;

        import com.example.LumiereSecrete.dto.UserRegistrationDto;
        import com.example.LumiereSecrete.model.User;
        import java.util.List;
        import java.util.Map;

public interface UserService {
    List<Map<String, Object>> findAll(String search, String sortBy, String sortDir);
    Map<String, Object> findById(Integer id);
    void delete(Integer id);
    Map<String, Object> getNewForm();
    String getRedirectUrl(String search, String sortBy, String sortDir);

    User findByEmail(String email);
    void save(UserRegistrationDto registrationDto);

    void save(Integer id, String firstname, String lastname, String email, String password);
    void updateWithoutPassword(Integer id, String firstname, String lastname, String email);
    void updateWithPassword(Integer id, String firstname, String lastname, String email, String password);
}
