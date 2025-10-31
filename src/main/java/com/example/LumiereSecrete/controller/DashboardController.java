package com.example.LumiereSecrete.controller;

import com.example.LumiereSecrete.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @Autowired
    private JdbcTemplate jdbc;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Получаем ключевые метрики

        // 1. Общее количество товаров
        Long productCount = jdbc.queryForObject("SELECT COUNT(*) FROM products", Long.class);
        model.addAttribute("productCount", productCount);

        // 2. Общее количество пользователей
        Long userCount = jdbc.queryForObject("SELECT COUNT(*) FROM users", Long.class);
        model.addAttribute("userCount", userCount);

        // 3. Общее количество магазинов
        Long storeCount = jdbc.queryForObject("SELECT COUNT(*) FROM stores", Long.class);
        model.addAttribute("storeCount", storeCount);

        // 4. Общее количество категорий
        Long categoryCount = jdbc.queryForObject("SELECT COUNT(*) FROM categories", Long.class);
        model.addAttribute("categoryCount", categoryCount);


        model.addAttribute("user", new User());
        return "dashboard"; // Предполагаем, что имя шаблона — dashboard.html
    }
}