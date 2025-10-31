package com.example.LumiereSecrete.controller;

import com.example.LumiereSecrete.service.UserRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import com.example.LumiereSecrete.model.User;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;
import java.util.List;

@Controller
@RequestMapping("/userroles")
public class UserRoleController {

    @Autowired
    private JdbcTemplate jdbc;

    @ModelAttribute("user")
    public User getUserObject() {
        return new User();
    }


    @Autowired
    private UserRoleService service;

    @GetMapping({"", "/edit/{id}"})
    public String list(@PathVariable(required = false) Long id, Model model) {
        // Список связей
        List<Map<String, Object>> userRoles = service.findAll();
        model.addAttribute("userroles", userRoles);

        // Объект для редактирования
        Map<String, Object> userRoleToEdit = (id != null)
                ? service.findById(id)
                : service.getNewForm();
        model.addAttribute("userRoleToEdit", userRoleToEdit);

        // Загружаем пользователей и роли для select
        List<Map<String, Object>> users = jdbc.queryForList("SELECT UserID, Email FROM Users ORDER BY Email");
        List<Map<String, Object>> roles = jdbc.queryForList("SELECT RoleID, RoleName FROM Roles ORDER BY RoleName");
        model.addAttribute("users", users);
        model.addAttribute("roles", roles);

        return "userroles";
    }


    @PostMapping("/save")
    public String save(
            @RequestParam(required = false) Long userroleid,
            @RequestParam Long userid,
            @RequestParam Long roleid
    ) {
        service.save(userroleid, userid, roleid);
        return service.getRedirectUrl();
    }
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        try {
            service.delete(id);
            ra.addFlashAttribute("success", "Роль успешно удалена!");
        } catch (Exception e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/userroles";
    }



}
