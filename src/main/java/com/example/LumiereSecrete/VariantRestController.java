package com.example.LumiereSecrete.api;

import com.example.LumiereSecrete.api.dto.VariantCreateRequest;
import com.example.LumiereSecrete.api.dto.VariantUpdateRequest;
import com.example.LumiereSecrete.api.error.NotFoundException;
import com.example.LumiereSecrete.controller.ProductVariantController.VariantForm;
import com.example.LumiereSecrete.service.ProductVariantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "Product Variants", description = "CRUD по вариантам товара")
@RestController
@RequestMapping("/api/variants")
public class VariantRestController {

    private final ProductVariantService variants;

    public VariantRestController(ProductVariantService variants) {
        this.variants = variants;
    }

    @Operation(summary = "Список вариантов с фильтром/сортировкой")
    @GetMapping
    public List<Map<String,Object>> list(
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "productvariantid") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir) {
        return variants.findAll(search, sortBy, sortDir);
    }

    @Operation(summary = "Получить вариант по id")
    @GetMapping("/{id}")
    public VariantForm get(@PathVariable Integer id) {
        VariantForm vf = variants.findById(id);
        if (vf == null) throw new NotFoundException("Вариант id=" + id + " не найден");
        return vf;
    }

    @Operation(summary = "Создать вариант")
    @PostMapping
    public ResponseEntity<Void> create(@RequestBody @Valid VariantCreateRequest req) {
        VariantForm f = map(req, null);
        variants.save(f);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @Operation(summary = "Обновить вариант")
    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable Integer id, @RequestBody @Valid VariantUpdateRequest req) {
        if (variants.findById(id) == null) throw new NotFoundException("Вариант id=" + id + " не найден");
        VariantForm f = map(req, id);
        variants.save(f);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Удалить вариант")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        variants.delete(id, null, "productvariantid", "DESC");
        return ResponseEntity.noContent().build();
    }

    private static VariantForm map(VariantCreateRequest r, Integer id) {
        VariantForm f = new VariantForm();
        f.setProductvariantid(id);
        f.setProductid(r.productId());
        f.setColorid(r.colorId());
        f.setSizeid(r.sizeId());
        f.setStructure(r.structure());
        f.setPrice(r.price());
        f.setPhoto(r.photo());
        f.setDescription(r.description());
        f.setQuantity(r.quantity());
        f.setStoreid(r.storeId());
        return f;
    }
    private static VariantForm map(VariantUpdateRequest r, Integer id) {
        return map(new VariantCreateRequest(
                r.productId(), r.colorId(), r.sizeId(),
                r.structure(), r.price(), r.photo(), r.description(), r.quantity(), r.storeId()
        ), id);
    }
}
