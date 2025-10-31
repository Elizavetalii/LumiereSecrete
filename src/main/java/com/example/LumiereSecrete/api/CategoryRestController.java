package com.example.LumiereSecrete.api;

import com.example.LumiereSecrete.api.dto.CategoryCreateRequest;
import com.example.LumiereSecrete.api.dto.CategoryUpdateRequest;
import com.example.LumiereSecrete.api.error.NotFoundException;
import com.example.LumiereSecrete.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Categories", description = "CRUD операции с категориями товаров")
@RestController
@RequestMapping("/api/categories")
public class CategoryRestController {

    private final CategoryService service;

    public CategoryRestController(CategoryService service) {
        this.service = service;
    }

    @Operation(summary = "Получить список категорий (с поиском и сортировкой)")
    @GetMapping
    public List<Map<String, Object>> list(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "categoryid") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDir
    ) {
        return service.findAll(search, sortBy, sortDir);
    }

    @Operation(summary = "Получить категорию по ID")
    @GetMapping("/{id}")
    public Map<String, Object> get(@PathVariable Integer id) {
        Map<String, Object> category = service.findById(id);
        if (category == null) {
            throw new NotFoundException("Категория id=" + id + " не найдена");
        }
        return category;
    }

    @Operation(summary = "Создать новую категорию")
    @PostMapping
    public ResponseEntity<Void> create(@RequestBody @Valid CategoryCreateRequest req) {
        service.save(null, req.name());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "Обновить категорию по ID")
    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable Integer id, @RequestBody @Valid CategoryUpdateRequest req) {
        if (service.findById(id) == null) {
            throw new NotFoundException("Категория id=" + id + " не найдена");
        }
        service.save(id, req.name());
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Удалить категорию по ID")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Удалить несколько категорий (batch delete)")
    @DeleteMapping
    public ResponseEntity<String> deleteMultiple(@RequestBody List<Integer> ids) {
        String result = service.deleteMultiple(ids);
        if (result != null && !result.isEmpty()) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(result);
        }
        return ResponseEntity.noContent().build();
    }
}