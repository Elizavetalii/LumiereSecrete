package com.example.LumiereSecrete.controller;
import com.example.LumiereSecrete.model.User;
import com.example.LumiereSecrete.service.ProductVariantService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.dao.EmptyResultDataAccessException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/variants")
public class ProductVariantController {

    private final ProductVariantService variantService;

    public ProductVariantController(ProductVariantService variantService) {
        this.variantService = variantService;
    }

    @GetMapping({"", "/edit/{id}"})
    public String list(

            @PathVariable(required = false) Integer id,
            @RequestParam(required = false) String search,
            @RequestParam(required = false, defaultValue = "productvariantid") String sortBy,
            @RequestParam(required = false, defaultValue = "DESC") String sortDir,
            Model model) {

        try {
            model.addAttribute("user", new User());
            model.addAttribute("variants", variantService.findAll(search, sortBy, sortDir));
            model.addAttribute("products", variantService.findAllProducts());
            model.addAttribute("colors", variantService.findAllColors());
            model.addAttribute("sizes", variantService.findAllSizes());
            model.addAttribute("stores", variantService.findAllStores());

            model.addAttribute("sortBy", sortBy);
            model.addAttribute("sortDir", sortDir);

            if (!model.containsAttribute("variant")) {
                if (id != null) {

                    VariantForm form = variantService.findById(id);
                    model.addAttribute("variant", form);
                } else {

                    model.addAttribute("variant", variantService.getNewForm());
                }
            }
        } catch (EmptyResultDataAccessException e) {
            return variantService.getRedirectUrl(search, sortBy, sortDir);
        } catch (Exception e) {
            model.addAttribute("error", "Ошибка загрузки данных: " + e.getMessage());
        }

        return "variants";
    }

    @PostMapping("/save")
    public String save(
            @ModelAttribute @Valid VariantForm form,
            BindingResult bindingResult,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "productvariantid") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir,
            Model model) {

        if (bindingResult.hasFieldErrors("price") && bindingResult.getFieldError("price").getCode().startsWith("typeMismatch")) {
            bindingResult.rejectValue("price", "typeMismatch", "Цена должна быть числом с точкой.");
        }
        if (bindingResult.hasFieldErrors("quantity") && bindingResult.getFieldError("quantity").getCode().startsWith("typeMismatch")) {
            bindingResult.rejectValue("quantity", "typeMismatch", "Количество должно быть целым числом.");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("variant", form);
            model.addAttribute("variants", variantService.findAll(search, sortBy, sortDir));

            model.addAttribute("products", variantService.findAllProducts());
            model.addAttribute("colors", variantService.findAllColors());
            model.addAttribute("sizes", variantService.findAllSizes());
            model.addAttribute("stores", variantService.findAllStores());
            model.addAttribute("sortBy", sortBy);
            model.addAttribute("sortDir", sortDir);

            return "variants";
        }

        variantService.save(form);
        return variantService.getRedirectUrl(search, sortBy, sortDir);
    }

    @GetMapping("/delete/{id}")
    public String delete(
            @PathVariable int id,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "productvariantid") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir,
            Model model) {

        try {
            variantService.delete(id, search, sortBy, sortDir);
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            return list(null, search, sortBy, sortDir, model);
        } catch (EmptyResultDataAccessException e) {
        }

        return variantService.getRedirectUrl(search, sortBy, sortDir);
    }


    @PostMapping("/delete-multiple")
    public String deleteMultiple(
            @RequestParam List<Integer> ids,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "productvariantid") String sortBy,
            @RequestParam(defaultValue = "DESC") String sortDir,
            Model model) {

        try {
            variantService.deleteMultiple(ids, search, sortBy, sortDir);
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            return list(null, search, sortBy, sortDir, model);
        }

        return variantService.getRedirectUrl(search, sortBy, sortDir);
    }

  public static class VariantForm {
        private Integer productvariantid;
        private Integer productid;
        private Integer colorid;
        private Integer sizeid;
        private String structure;

        @NotNull(message = "Цена обязательна.")
        @Min(value = 0, message = "Цена не может быть отрицательной.")
        private Double price;

        private String photo;
        private String description;

        @NotNull(message = "Количество обязательно.")
        @Min(value = 0, message = "Количество не может быть отрицательным.")
        private Integer quantity;

        private Integer storeid;

        public Integer getProductvariantid() { return productvariantid; }
        public void setProductvariantid(Integer id) { this.productvariantid = id; }
        public Integer getProductid() { return productid; }
        public void setProductid(Integer id) { this.productid = id; }
        public Integer getColorid() { return colorid; }
        public void setColorid(Integer id) { this.colorid = id; }
        public Integer getSizeid() { return sizeid; }
        public void setSizeid(Integer id) { this.sizeid = id; }
        public String getStructure() { return structure; }
        public void setStructure(String s) { this.structure = s; }
        public Double getPrice() { return price; }
        public void setPrice(Double p) { this.price = p; }
        public String getPhoto() { return photo; }
        public void setPhoto(String p) { this.photo = p; }
        public String getDescription() { return description; }
        public void setDescription(String d) { this.description = d; }
        public Integer getQuantity() { return quantity; }
        public void setQuantity(Integer q) { this.quantity = q; }
        public Integer getStoreid() { return storeid; }
        public void setStoreid(Integer id) { this.storeid = id; }
    }
}
