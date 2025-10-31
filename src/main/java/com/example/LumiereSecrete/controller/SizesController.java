package com.example.LumiereSecrete.controller;

import com.example.LumiereSecrete.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

@Controller
@RequestMapping("/sizes")
public class SizesController {

    @Autowired
    private JdbcTemplate jdbc;

    private String getRedirectUrl() {
        return "redirect:/sizes";
    }

    private boolean isSizeReferenced(int id) {
        Long count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM productvariant WHERE sizeid = ?",
                Long.class, id
        );
        return count != null && count > 0;
    }

    @GetMapping({"", "/edit/{id}"})
    public String list(@PathVariable(required = false) Integer id, Model model) {
        List<Map<String, Object>> sizes = jdbc.queryForList("SELECT sizeid, size FROM sizes ORDER BY sizeid DESC");
        model.addAttribute("sizes", sizes);
        model.addAttribute("user", new User());
        if (!model.containsAttribute("sizeToEdit")) {
            if (id != null) {
                Map<String, Object> sizeToEdit = jdbc.queryForMap(
                        "SELECT sizeid, size FROM sizes WHERE sizeid = ?", id);
                model.addAttribute("sizeToEdit", sizeToEdit);
            } else {
                Map<String, Object> newSizeMap = new HashMap<>();
                newSizeMap.put("sizeid", null);
                newSizeMap.put("size", "");
                model.addAttribute("sizeToEdit", newSizeMap);
            }
        }

        return "sizes";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) Integer sizeid, @RequestParam String size) {
        if (sizeid == null) {
            jdbc.update("INSERT INTO sizes(size) VALUES (?)", size);
        } else {
            jdbc.update("UPDATE sizes SET size=? WHERE sizeid=?", size, sizeid);
        }
        return getRedirectUrl();
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable int id, Model model) {

        // ПРОВЕРКА ЦЕЛОСТНОСТИ
        if (isSizeReferenced(id)) {
            model.addAttribute("error", "Ошибка: Размер ID " + id + " используется в вариантах товаров и не может быть удален.");
            return list(null, model);
        }

        jdbc.update("DELETE FROM sizes WHERE sizeid = ?", id);
        return getRedirectUrl();
    }
}
