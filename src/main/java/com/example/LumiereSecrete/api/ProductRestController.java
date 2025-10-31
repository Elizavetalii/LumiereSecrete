package com.example.LumiereSecrete.api;

import com.example.LumiereSecrete.api.dto.ProductCreateRequest;
import com.example.LumiereSecrete.api.dto.ProductUpdateRequest;
import com.example.LumiereSecrete.api.error.NotFoundException;
import com.example.LumiereSecrete.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Products", description = "CRUD операций с товарами")
@RestController
@RequestMapping("/api/products")
public class ProductRestController {

    private final ProductService products;

    public ProductRestController(ProductService products) {
        this.products = products;
    }

    @Operation(summary = "Список товаров (с опц. поиском/сортировкой)")
    @GetMapping
    public List<Map<String,Object>> list(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "productid") String sortBy,
            @RequestParam(defaultValue = "ASC") String sortDir
    ) {
        return products.findAll(search, sortBy, sortDir);
    }

    @Operation(summary = "Получить товар по id")
    @GetMapping("/{id}")
    public Map<String,Object> get(@PathVariable Integer id) {
        Map<String,Object> p = products.findById(id);
        if (p == null) throw new NotFoundException("Товар id=" + id + " не найден");
        return p;
    }

    @Operation(summary = "Создать товар")
    @PostMapping
    public ResponseEntity<Void> create(@RequestBody @Valid ProductCreateRequest req) {
        products.save(null, req.name(), req.categoryId());
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "Обновить товар")
    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable Integer id, @RequestBody @Valid ProductUpdateRequest req) {
        if (products.findById(id) == null) throw new NotFoundException("Товар id=" + id + " не найден");
        products.save(id, req.name(), req.categoryId());
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Удалить товар")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        products.delete(id);
        return ResponseEntity.noContent().build();
    }
}
