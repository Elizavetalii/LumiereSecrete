package com.example.LumiereSecrete.service;

import com.example.LumiereSecrete.repository.ColorRepository;
import org.springframework.stereotype.Service;
import org.springframework.dao.EmptyResultDataAccessException;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
public class ColorServiceImpl implements ColorService {

    private final ColorRepository colorRepository;

    public ColorServiceImpl(ColorRepository colorRepository) {
        this.colorRepository = colorRepository;
    }

    @Override
    public List<Map<String, Object>> findAll(String search) {
        return colorRepository.findAll(search);
    }

    @Override
    public Map<String, Object> findById(Integer id) {
        try {
            return colorRepository.findById(id);
        } catch (EmptyResultDataAccessException e) {
            throw new EmptyResultDataAccessException("Цвет с ID " + id + " не найден.", 1);
        }
    }

    @Override
    public void save(Integer id, String namecolor, String colorcode) {
        // Здесь должна быть дополнительная бизнес-логика (например, валидация HEX-кода)
        colorRepository.save(id, namecolor, colorcode);
    }

    @Override
    public void delete(Integer id) {
        if (colorRepository.isReferenced(id)) {
            throw new IllegalStateException("Цвет ID " + id + " используется в вариантах товаров и не может быть удален.");
        }
        colorRepository.deleteById(id);
    }

    @Override
    public String getRedirectUrl(String search) {
        if (search != null && !search.isBlank()) {
            return "redirect:/colors?search=" + search;
        }
        return "redirect:/colors";
    }

    @Override
    public Map<String, Object> getNewForm() {
        Map<String, Object> newColorMap = new HashMap<>();
        newColorMap.put("gemstoneid", null);
        newColorMap.put("namecolor", "");
        newColorMap.put("colorcode", "");
        return newColorMap;
    }
}
