package com.example.LumiereSecrete.controller;

import com.example.LumiereSecrete.service.CategoryService;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;
    private final RestTemplate restTemplate;

    public CategoryController(CategoryService categoryService, RestTemplate restTemplate) {
        this.categoryService = categoryService;
        this.restTemplate = restTemplate;
    }

    @GetMapping
    public String list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false, defaultValue = "categoryid") String sortBy,
            @RequestParam(required = false, defaultValue = "ASC") String sortDir,
            @RequestParam(required = false) Integer categoryid,
            Model model) {

        // Заглушка для пользователя
        Map<String, Object> user = new HashMap<>();
        user.put("username", "admin");
        user.put("firstName", "Администратор");
        user.put("lastName", "");
        user.put("role", "ROLE_ADMIN");
        model.addAttribute("user", user);

        Map<String, Object> categoryToEdit = getNewForm();
        if (categoryid != null) {
            try {
                // Пробуем через API
                ResponseEntity<Map> response = restTemplate.getForEntity(
                        "http://localhost:8080/api/categories/" + categoryid, Map.class);
                if (response.getStatusCode().is2xxSuccessful()) {
                    categoryToEdit = response.getBody();
                }
            } catch (Exception e) {
                // Fallback на сервис
                try {
                    Map<String, Object> category = categoryService.findById(categoryid);
                    if (category != null) {
                        categoryToEdit = category;
                    }
                } catch (Exception ex) {
                    System.err.println("Fallback также не сработал: " + ex.getMessage());
                }
            }
        }

        // Получаем список категорий - сначала пробуем через сервис напрямую
        try {
            List<Map<String, Object>> categories = categoryService.findAll(search, sortBy, sortDir);
            model.addAttribute("categories", categories);

            // Дополнительно пробуем через API для отладки
            try {
                String apiUrl = buildApiUrl(search, sortBy, sortDir);
                ResponseEntity<Map[]> apiResponse = restTemplate.getForEntity(apiUrl, Map[].class);
                if (apiResponse.getStatusCode().is2xxSuccessful()) {
                    System.out.println("API работает! Загружено: " + apiResponse.getBody().length + " категорий");
                }
            } catch (Exception apiException) {
                System.out.println("API пока не работает, используем прямой сервис");
            }

        } catch (Exception e) {
            System.err.println("Ошибка при загрузке категорий: " + e.getMessage());
            model.addAttribute("categories", List.of());
            model.addAttribute("error", "Ошибка загрузки категорий: " + e.getMessage());
        }

        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("categoryToEdit", categoryToEdit);
        model.addAttribute("search", search);
        return "categories";
    }

    @PostMapping("/save")
    public String saveCategory(
            @RequestParam(required = false) Integer categoryid,
            @RequestParam String name,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "categoryid") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDir,
            Model model) {

        try {
            // Сначала пробуем через сервис напрямую
            categoryService.save(categoryid, name);

            // Затем пробуем через API (асинхронно, не ждем результат)
            try {
                Map<String, String> request = new HashMap<>();
                request.put("name", name);

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_JSON);
                HttpEntity<Map<String, String>> entity = new HttpEntity<>(request, headers);

                if (categoryid == null) {
                    restTemplate.postForEntity("http://localhost:8080/api/categories", entity, Void.class);
                } else {
                    restTemplate.put("http://localhost:8080/api/categories/" + categoryid, entity);
                }
            } catch (Exception apiException) {
                System.out.println("API сохранение не сработало, но сервис отработал");
            }

        } catch (Exception e) {
            model.addAttribute("error", "Ошибка сохранения категории: " + e.getMessage());
            return list(search, sortBy, sortDir, categoryid, model);
        }

        return getRedirectUrl(search, sortBy, sortDir);
    }

    @GetMapping("/delete/{id}")
    public String deleteCategory(@PathVariable Integer id,
                                 @RequestParam(required = false) String search,
                                 @RequestParam(defaultValue = "categoryid") String sortBy,
                                 @RequestParam(defaultValue = "ASC") String sortDir) {

        try {
            // Сначала через сервис
            categoryService.delete(id);

            // Затем через API
            try {
                restTemplate.delete("http://localhost:8080/api/categories/" + id);
            } catch (Exception apiException) {
                System.out.println("API удаление не сработало, но сервис отработал");
            }

        } catch (Exception e) {
            System.err.println("Ошибка при удалении категории: " + e.getMessage());
        }

        return getRedirectUrl(search, sortBy, sortDir);
    }

    @PostMapping("/delete-multiple")
    public String deleteMultiple(@RequestParam(required = false) List<Integer> ids,
                                 @RequestParam(required = false) String search,
                                 @RequestParam(defaultValue = "categoryid") String sortBy,
                                 @RequestParam(defaultValue = "ASC") String sortDir,
                                 Model model) {

        if (ids != null && !ids.isEmpty()) {
            try {
                for (Integer id : ids) {
                    categoryService.delete(id);
                }

                // Пробуем через API
                try {
                    for (Integer id : ids) {
                        restTemplate.delete("http://localhost:8080/api/categories/" + id);
                    }
                } catch (Exception apiException) {
                    System.out.println("API множественное удаление не сработало, но сервис отработал");
                }

            } catch (Exception e) {
                model.addAttribute("error", "Ошибка удаления категорий: " + e.getMessage());
            }
        }

        return getRedirectUrl(search, sortBy, sortDir);
    }

    // Диагностический метод
    @GetMapping("/test-api")
    @ResponseBody
    public String testApi() {
        try {
            String apiUrl = "http://localhost:8080/api/categories";
            ResponseEntity<String> response = restTemplate.getForEntity(apiUrl, String.class);
            return "Status: " + response.getStatusCode() + "\nBody: " + response.getBody();
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }

    // Вспомогательные методы
    private String buildApiUrl(String search, String sortBy, String sortDir) {
        StringBuilder url = new StringBuilder("http://localhost:8080/api/categories?");
        if (search != null && !search.isBlank()) {
            url.append("search=").append(search).append("&");
        }
        url.append("sortBy=").append(sortBy).append("&");
        url.append("sortDir=").append(sortDir);
        return url.toString();
    }

    private String getRedirectUrl(String search, String sortBy, String sortDir) {
        StringBuilder url = new StringBuilder("redirect:/categories?");
        if (search != null && !search.isBlank()) {
            url.append("search=").append(search).append("&");
        }
        url.append("sortBy=").append(sortBy).append("&");
        url.append("sortDir=").append(sortDir);
        return url.toString();
    }

    private Map<String, Object> getNewForm() {
        Map<String, Object> newCategoryMap = new HashMap<>();
        newCategoryMap.put("categoryid", null);
        newCategoryMap.put("name", "");
        return newCategoryMap;
    }
}