package com.example.LumiereSecrete.service;

import com.example.LumiereSecrete.repository.UserRoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.dao.EmptyResultDataAccessException;

import java.util.List;
import java.util.Map;

@Service
public class UserRoleServiceImpl implements UserRoleService {

    private final UserRoleRepository repo;

    public UserRoleServiceImpl(UserRoleRepository repo) {
        this.repo = repo;
    }

    @Override
    public String getRedirectUrl() {
        return "redirect:/userroles";
    }

    @Override
    public List<Map<String, Object>> findAll() {
        return repo.findAll();
    }

    @Override
    public Map<String, Object> findById(Long id) throws EmptyResultDataAccessException {
        return repo.findById(id);
    }

    @Override
    public void save(Long id, Long userId, Long roleId) {
        repo.save(id, userId, roleId);
    }

    @Override
    public void delete(Long id) throws EmptyResultDataAccessException {
        repo.deleteById(id);
    }



    @Override
    public Map<String, Object> getNewForm() {
        return repo.getNewForm();
    }
}
