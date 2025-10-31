package com.example.LumiereSecrete.controller;

import com.example.LumiereSecrete.model.User;
import com.example.LumiereSecrete.service.ColorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.dao.EmptyResultDataAccessException;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/colors")
public class ColorController {

    private final ColorService colorService;

    public ColorController(ColorService colorService) {
        this.colorService = colorService;
    }

    @GetMapping({"", "/edit/{id}"})
    public String list(@PathVariable(required = false) Integer id,
                       @RequestParam(required = false) String search,
                       Model model) {

        List<Map<String, Object>> colors = colorService.findAll(search);
        model.addAttribute("colors", colors);
        model.addAttribute("user", new User());
        if (!model.containsAttribute("colorToEdit")) {
            if (id != null) {
                try {
                    Map<String, Object> colorToEdit = colorService.findById(id);
                    model.addAttribute("colorToEdit", colorToEdit);
                } catch (EmptyResultDataAccessException e) {
                    return colorService.getRedirectUrl(search);
                }
            } else {
                model.addAttribute("colorToEdit", colorService.getNewForm());
            }
        }

        return "colors";
    }

    @PostMapping("/save")
    public String save(
            @RequestParam(required = false) Integer gemstoneid,
            @RequestParam String namecolor,
            @RequestParam String colorcode,
            @RequestParam(required = false) String search) {

        colorService.save(gemstoneid, namecolor, colorcode);

        return colorService.getRedirectUrl(search);
    }

    @GetMapping("/delete/{id}")
    public String delete(
            @PathVariable int id,
            @RequestParam(required = false) String search,
            Model model) {

        try {
            colorService.delete(id);
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            return list(null, search, model);
        } catch (EmptyResultDataAccessException e) {
            // Игнорируем, если запись не найдена
        }

        return colorService.getRedirectUrl(search);
    }
}
