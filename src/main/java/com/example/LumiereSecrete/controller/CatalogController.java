package com.example.LumiereSecrete.controller;

import com.example.LumiereSecrete.model.ProductVariant;
import com.example.LumiereSecrete.model.User;
import com.example.LumiereSecrete.service.CartService;
import com.example.LumiereSecrete.service.ProductVariantCatalogService;
import com.example.LumiereSecrete.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Collections;
import java.util.List;

@Controller
@RequestMapping("/catalog")
public class CatalogController {

    private final ProductVariantCatalogService productVariantService;
    private final CartService cartService;
    private final UserService userService;

    public CatalogController(ProductVariantCatalogService productVariantService,
                             CartService cartService,
                             UserService userService) {
        this.productVariantService = productVariantService;
        this.cartService = cartService;
        this.userService = userService;
    }

    @GetMapping
    public String showCatalog(Model model, Authentication authentication) {
        // 1. Получение всех вариантов (так как JS будет запрашивать их отдельно,
        // но оставим этот код для возможного рендеринга через Thymeleaf)
        // List<ProductVariant> variants = productVariantService.getAll();
        // model.addAttribute("variants", variants);

        // 2. Получение ID вариантов, которые уже в корзине
        List<Long> cartVariantIds = Collections.emptyList();

        if (authentication != null && authentication.isAuthenticated()
                && !authentication.getPrincipal().equals("anonymousUser")) {

            User user = userService.findByEmail(authentication.getName());

            // Важная проверка, если user-объект не был найден
            if (user != null) {
                cartVariantIds = cartService.getCartItems(user).stream()
                        .map(item -> item.getProductVariant().getId())
                        .toList();
            }
        }

        // !!! ЭТО КЛЮЧЕВОЙ МОМЕНТ: передача списка в Thymeleaf
        model.addAttribute("cartVariantIds", cartVariantIds);

        return "catalog";
    }
}