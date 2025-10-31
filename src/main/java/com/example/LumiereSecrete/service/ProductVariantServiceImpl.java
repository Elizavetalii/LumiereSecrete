package com.example.LumiereSecrete.service;

import com.example.LumiereSecrete.controller.ProductVariantController.VariantForm;
import com.example.LumiereSecrete.repository.ProductVariantRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ProductVariantServiceImpl implements ProductVariantService {

    private final ProductVariantRepository variantRepository;

    public ProductVariantServiceImpl(ProductVariantRepository variantRepository) {
        this.variantRepository = variantRepository;
    }

    @Override
    public String getRedirectUrl(String search, String sortBy, String sortDir) {
        String finalSortBy = (sortBy != null && !sortBy.isBlank()) ? sortBy : "productvariantid";
        String finalSortDir = (sortDir != null && !sortDir.isBlank()) ? sortDir : "DESC";

        StringBuilder url = new StringBuilder("redirect:/variants?");
        if (search != null && !search.isBlank()) {
            url.append("search=").append(search).append("&");
        }
        url.append("sortBy=").append(finalSortBy).append("&");
        url.append("sortDir=").append(finalSortDir);
        return url.toString();
    }

    @Override
    public List<Map<String, Object>> findAll(String search, String sortBy, String sortDir) {
        return variantRepository.findAll(search, sortBy, sortDir);
    }

    @Override
    public VariantForm findById(Integer id) throws EmptyResultDataAccessException {
        return variantRepository.findById(id);
    }

    @Override
    public void save(VariantForm form) {
        variantRepository.save(form);
    }

    @Override
    public void delete(Integer id, String search, String sortBy, String sortDir)
            throws IllegalStateException, EmptyResultDataAccessException {
        try {
            variantRepository.deleteById(id);
        } catch (DataIntegrityViolationException e) {
            // FK-ограничение не дало удалить
            throw new IllegalStateException(
                    "Нельзя удалить вариант ID " + id + ": он используется в заказах."
            );
        }
    }

    @Override
    public void deleteMultiple(List<Integer> ids, String search, String sortBy, String sortDir)
            throws IllegalStateException {
        if (ids == null || ids.isEmpty()) return;

        List<Integer> undeletable = new ArrayList<>();
        for (Integer id : ids) {
            try {
                variantRepository.deleteById(id);
            } catch (DataIntegrityViolationException ex) {
                undeletable.add(id);
            }
        }
        if (!undeletable.isEmpty()) {
            throw new IllegalStateException(
                    "Не удалось удалить (используются в заказах): " + undeletable
            );
        }
    }

    @Override
    public List<Map<String, Object>> findAllProducts() {
        return variantRepository.findAllProducts();
    }

    @Override
    public List<Map<String, Object>> findAllColors() {
        return variantRepository.findAllColors();
    }

    @Override
    public List<Map<String, Object>> findAllSizes() {
        return variantRepository.findAllSizes();
    }

    @Override
    public List<Map<String, Object>> findAllStores() {
        return variantRepository.findAllStores();
    }

    @Override
    public VariantForm getNewForm() {
        return variantRepository.getNewForm();
    }
}
