package com.example.LumiereSecrete.api;

import com.example.LumiereSecrete.model.ProductVariant;
import com.example.LumiereSecrete.model.User;
import com.example.LumiereSecrete.service.CartService;
import com.example.LumiereSecrete.service.ProductVariantCatalogService;
import com.example.LumiereSecrete.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/catalog")
public class CatalogRestController {

    private final ProductVariantCatalogService productService;
    private final CartService cartService;
    private final UserService userService;

    public CatalogRestController(ProductVariantCatalogService productService,
                                 CartService cartService,
                                 UserService userService) {
        this.productService = productService;
        this.cartService = cartService;
        this.userService = userService;
    }

    // Возвращаем весь каталог (используется в JS)
    @GetMapping
    public ResponseEntity<List<ProductVariant>> getCatalog() {
        return ResponseEntity.ok(productService.getAll());
    }

    // Возвращаем конкретный вариант товара
    @GetMapping("/{id}")
    public ResponseEntity<ProductVariant> getVariant(@PathVariable Long id) {
        return ResponseEntity.ok(productService.getById(id));
    }

    // Добавление товара в корзину (через JS fetch)
    @PostMapping("/add/{variantId}")
    public ResponseEntity<String> addToCart(@PathVariable Long variantId,
                                            @RequestParam(defaultValue = "1") int quantity,
                                            Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body("Необходима авторизация");
        }

        User user = userService.findByEmail(authentication.getName());
        ProductVariant variant = productService.getById(variantId);

        if (variant == null) {
            return ResponseEntity.badRequest().body("Товар не найден");
        }

        cartService.addToCart(user, variant, quantity);
        return ResponseEntity.ok("Товар добавлен в корзину");
    }
/*
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<ProductVariant> createProduct(@RequestBody ProductVariant productVariant) {
        return ResponseEntity.ok(productService.save(productVariant));
    }

    // Обновить товар
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<ProductVariant> updateProduct(@PathVariable Long id,
                                                        @RequestBody ProductVariant productVariant) {
        productVariant.setId(id);
        return ResponseEntity.ok(productService.save(productVariant));
    }

    // Удалить товар
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MANAGER')")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }

 */
}
