package com.example.LumiereSecrete.service;

import com.example.LumiereSecrete.model.Category;
import com.example.LumiereSecrete.repository.CategoryRepository;
import jakarta.validation.ValidationException;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    // УДАЛИТЕ все новые методы - оставьте ТОЛЬКО старые работающие

    @Override
    public List<Map<String, Object>> findAll(String search, String sortBy, String sortDir) {
        return categoryRepository.findAll(search, sortBy, sortDir);
    }

    @Override
    public Map<String, Object> findById(Integer id) {
        return categoryRepository.findById(id);
    }

    @Override
    public String save(Integer id, String name) {
        if (name.isBlank()) {
            return "Название категории не может быть пустым.";
        }
        if (!categoryRepository.isNameUnique(name, id)) {
            return "Категория с таким названием уже существует.";
        }
        categoryRepository.save(id, name);
        return null;
    }

    @Override
    public void delete(Integer id) {
        if (categoryRepository.isReferenced(id)) {
            throw new IllegalStateException("Категория ID " + id + " используется в таблице товаров и не может быть удалена.");
        }
        categoryRepository.deleteById(id);
    }

    @Override
    public String deleteMultiple(List<Integer> ids) {
        if (ids == null || ids.isEmpty()) {
            return null;
        }

        List<Integer> deletableIds = new ArrayList<>();
        List<Integer> undeletableIds = new ArrayList<>();

        for (Integer id : ids) {
            if (categoryRepository.isReferenced(id)) {
                undeletableIds.add(id);
            } else {
                deletableIds.add(id);
            }
        }

        if (!deletableIds.isEmpty()) {
            categoryRepository.deleteMultiple(deletableIds);
        }

        if (!undeletableIds.isEmpty()) {
            return "Не удалось удалить следующие категории (используются в товарах): " + undeletableIds;
        }
        return null;
    }

    @Override
    public String getRedirectUrl(String search, String sortBy, String sortDir) {
        String finalSortBy = (sortBy != null && !sortBy.isBlank()) ? sortBy : "categoryid";
        String finalSortDir = (sortDir != null && !sortDir.isBlank()) ? sortDir : "DESC";

        StringBuilder url = new StringBuilder("redirect:/categories?");
        if (search != null && !search.isBlank()) {
            url.append("search=").append(search).append("&");
        }
        url.append("sortBy=").append(finalSortBy).append("&");
        url.append("sortDir=").append(finalSortDir);

        return url.toString();
    }

    @Override
    public Map<String, Object> getNewForm() {
        Map<String, Object> newCategoryMap = new HashMap<>();
        newCategoryMap.put("categoryid", null);
        newCategoryMap.put("name", "");
        return newCategoryMap;
    }
}