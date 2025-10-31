package com.example.LumiereSecrete.api;

import com.example.LumiereSecrete.model.ProductVariant;
import com.example.LumiereSecrete.model.User;
import com.example.LumiereSecrete.service.CartService;
import com.example.LumiereSecrete.service.ProductVariantCatalogService;
import com.example.LumiereSecrete.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class CartRestController {

    private final CartService cartService;
    private final UserService userService;
    private final ProductVariantCatalogService productService;

    public CartRestController(CartService cartService,
                              UserService userService,
                              ProductVariantCatalogService productService) {
        this.cartService = cartService;
        this.userService = userService;
        this.productService = productService;
    }

    // Получить содержимое корзины (JSON)
    @GetMapping
    public ResponseEntity<?> getCart(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().equals("anonymousUser")) {
            return ResponseEntity.status(401).body("Необходима авторизация");
        }
        User user = userService.findByEmail(auth.getName());
        return ResponseEntity.ok(cartService.getCartItems(user));
    }

    @PostMapping("/add/{variantId}")
    public ResponseEntity<String> addToCart(@PathVariable Long variantId,
                                            @RequestParam(defaultValue = "1") int quantity,
                                            Authentication authentication) {

        System.out.println("=== API ADD TO CART DEBUG ===");
        System.out.println("Authentication: " + authentication);
        System.out.println("Authenticated: " + (authentication != null ? authentication.isAuthenticated() : "null"));
        System.out.println("Principal: " + (authentication != null ? authentication.getPrincipal() : "null"));
        System.out.println("Name: " + (authentication != null ? authentication.getName() : "null"));

        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(401).body("Необходима авторизация");
        }

        User user = userService.findByEmail(authentication.getName());
        System.out.println("Found user: " + (user != null ? user.getId() + " - " + user.getEmail() : "NULL"));

        ProductVariant variant = productService.getById(variantId);

        if (variant == null) {
            return ResponseEntity.badRequest().body("Товар не найден");
        }

        cartService.addToCart(user, variant, quantity);
        return ResponseEntity.ok("Товар добавлен в корзину");
    }


    // Удалить товар
    @DeleteMapping("/remove/{itemId}")
    public ResponseEntity<String> removeItem(@PathVariable Long itemId, Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(401).body("Необходима авторизация");
        }

        User user = userService.findByEmail(auth.getName());
        cartService.removeItem(user, itemId);
        return ResponseEntity.ok("Товар удалён из корзины");
    }

    // Обновить количество товара
    @PatchMapping("/update/{itemId}")
    public ResponseEntity<String> updateQuantity(@PathVariable Long itemId,
                                                 @RequestParam int quantity,
                                                 Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(401).body("Необходима авторизация");
        }

        User user = userService.findByEmail(auth.getName());
        cartService.updateQuantity(user, itemId, quantity);
        return ResponseEntity.ok("Количество обновлено");
    }

    @DeleteMapping
    public ResponseEntity<?> clearCart(Authentication auth) {
        User user = userService.findByEmail(auth.getName());
        cartService.clearCart(user);
        return ResponseEntity.ok().build();
    }

    // Получить итоговую сумму
    @GetMapping("/total")
    public ResponseEntity<BigDecimal> getCartTotal(Authentication auth) {
        User user = userService.findByEmail(auth.getName());
        return ResponseEntity.ok(cartService.getTotalPrice(user));
    }
}
