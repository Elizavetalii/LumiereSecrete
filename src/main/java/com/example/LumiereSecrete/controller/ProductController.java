package com.example.LumiereSecrete.controller;

import com.example.LumiereSecrete.model.User;
import com.example.LumiereSecrete.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.dao.EmptyResultDataAccessException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

@Controller
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping({"", "/edit/{id}"})
    public String list(

            @PathVariable(required = false) Integer id,
            @RequestParam(required = false) String search,
            @RequestParam(required = false, defaultValue = "productid") String sortBy,
            @RequestParam(required = false, defaultValue = "DESC") String sortDir,
            Model model) {

        try {
            model.addAttribute("user", new User());
            model.addAttribute("products", productService.findAll(search, sortBy, sortDir));
            model.addAttribute("categories", productService.findAllCategories());

            model.addAttribute("sortBy", sortBy);
            model.addAttribute("sortDir", sortDir);

            if (!model.containsAttribute("productToEdit")) {
                if (id != null) {
                    Map<String, Object> productToEdit = productService.findById(id);
                    model.addAttribute("productToEdit", productToEdit);
                } else {
                    model.addAttribute("productToEdit", productService.getNewForm());
                }
            }
        } catch (EmptyResultDataAccessException e) {
            model.addAttribute("error", "Ошибка: Запрошенный товар не найден.");
            model.addAttribute("productToEdit", productService.getNewForm());
            return "products";
        } catch (Exception e) {
            model.addAttribute("error", "Ошибка загрузки данных: " + e.getMessage());
            model.addAttribute("productToEdit", productService.getNewForm());
            return "products";
        }

        return "products";
    }


    @PostMapping("/save")
    public String save(
            @RequestParam(required = false) Integer productid,
            @RequestParam String name,
            @RequestParam(required = false) Integer categoryid,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "productid") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir,
            Model model) {

        try {

            productService.save(productid, name, categoryid);
        } catch (Exception e) {
            model.addAttribute("error", "Ошибка при сохранении: " + e.getMessage());

            return list(productid, search, sortBy, sortDir, model);
        }

        return productService.getRedirectUrl(search, sortBy, sortDir);
    }


    @GetMapping("/delete/{id}")
    public String delete(
            @PathVariable int id,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "productid") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir,
            Model model) {

        try {

            productService.delete(id);
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());

            return list(null, search, sortBy, sortDir, model);
        } catch (EmptyResultDataAccessException e) {

        }

        return productService.getRedirectUrl(search, sortBy, sortDir);
    }
}
