package com.example.LumiereSecrete.controller;

import com.example.LumiereSecrete.model.CartItem;
import com.example.LumiereSecrete.model.User;
import com.example.LumiereSecrete.service.CartService;
import com.example.LumiereSecrete.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/cart")
public class CartController {

    private final CartService cartService;
    private final UserService userService;

    public CartController(CartService cartService, UserService userService) {
        this.cartService = cartService;
        this.userService = userService;
    }

    @GetMapping
    public String viewCart(Authentication auth, Model model) {
        // 1. Проверка авторизации
        if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().equals("anonymousUser")) {
            return "redirect:/login";
        }

        // 2. Получаем User из базы данных по email
        User user = userService.findByEmail(auth.getName());

        if (user == null) {
            return "redirect:/login";
        }

        // 3. Получаем данные корзины через сервис (прямой вызов)
        List<CartItem> cartItems = cartService.getCartItems(user);
        BigDecimal total = cartService.getTotalPrice(user);

        // 4. Передаем данные в шаблон
        model.addAttribute("cartItems", cartItems);
        model.addAttribute("total", total);

        return "cart";
    }
}