package com.example.LumiereSecrete.service;

import com.example.LumiereSecrete.repository.SizesRepository;
import org.springframework.stereotype.Service;
import org.springframework.dao.EmptyResultDataAccessException;

import java.util.List;
import java.util.Map;

@Service
public class SizesServiceImpl implements SizesService {

    private final SizesRepository sizesRepository;

    public SizesServiceImpl(SizesRepository sizesRepository) {
        this.sizesRepository = sizesRepository;
    }

    @Override
    public String getRedirectUrl() {
        return "redirect:/sizes";
    }

    @Override
    public List<Map<String, Object>> findAll() {
        return sizesRepository.findAll();
    }

    @Override
    public Map<String, Object> findById(Integer id) throws EmptyResultDataAccessException {
        return sizesRepository.findById(id);
    }

    @Override
    public void save(Integer id, String size) {
        sizesRepository.save(id, size);
    }

    @Override
    public void delete(Integer id) throws IllegalStateException, EmptyResultDataAccessException {
        if (sizesRepository.isReferenced(id)) {
            throw new IllegalStateException("Ошибка: Размер ID " + id + " используется в вариантах товаров и не может быть удален.");
        }
        sizesRepository.deleteById(id);
    }

    @Override
    public Map<String, Object> getNewForm() {
        return sizesRepository.getNewForm();
    }
}
