package com.example.LumiereSecrete.controller;

import com.example.LumiereSecrete.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/stores")
public class StoreController {

    @Autowired
    private JdbcTemplate jdbc;

    private String getRedirectUrl() {
        return "redirect:/stores";
    }

    private boolean isStoreReferenced(int id) {
        try {
            Long count = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM productvariant WHERE storeid = ?",
                    Long.class, id
            );
            return count != null && count > 0;
        } catch (Exception e) {
            return false;
        }
    }

    @GetMapping({"", "/edit/{id}"})
    public String list(@PathVariable(required = false) Integer id, Model model) {

        String sql = """
            SELECT s.storeid, s.name, s.businesshours, s.addressid, a.city, a.street
            FROM stores s
            LEFT JOIN address a ON s.addressid = a.addressid
            ORDER BY s.storeid DESC
        """;
        model.addAttribute("user", new User());
        model.addAttribute("stores", jdbc.queryForList(sql));
        model.addAttribute("address", jdbc.queryForList("SELECT addressid, city, street FROM address"));

        if (!model.containsAttribute("storeToEdit")) {
            if (id != null) {
                Map<String, Object> storeToEdit = jdbc.queryForMap(
                        "SELECT storeid, name, addressid, businesshours FROM stores WHERE storeid=?", id);
                model.addAttribute("storeToEdit", storeToEdit);
            } else {
                Map<String, Object> newStoreMap = new HashMap<>();
                newStoreMap.put("storeid", null);
                newStoreMap.put("name", "");
                newStoreMap.put("addressid", null);
                newStoreMap.put("businesshours", "");
                model.addAttribute("storeToEdit", newStoreMap);
            }
        }

        return "stores";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) Integer storeid,
                       @RequestParam String name,
                       @RequestParam Integer addressid,
                       @RequestParam String openTime,
                       @RequestParam String closeTime) {

        String businessHours = openTime + "–" + closeTime;

        if (storeid != null) {
            jdbc.update("UPDATE stores SET name=?, addressid=?, businesshours=? WHERE storeid=?",
                    name, addressid, businessHours, storeid);
        } else {
            jdbc.update("INSERT INTO stores(name, addressid, businesshours) VALUES (?, ?, ?)",
                    name, addressid, businessHours);
        }

        return "redirect:/stores";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable int id, Model model) {
        if (isStoreReferenced(id)) {
            model.addAttribute("error", "Ошибка: Магазин ID " + id + " используется в вариантах товаров и не может быть удален.");
            return list(null, model);
        }
        jdbc.update("DELETE FROM stores WHERE storeid=?", id);
        return getRedirectUrl();
    }
}
