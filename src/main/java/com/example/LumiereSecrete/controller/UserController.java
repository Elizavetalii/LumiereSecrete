package com.example.LumiereSecrete.controller;

import com.example.LumiereSecrete.model.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/users")
public class UserController {

    @Autowired
    private JdbcTemplate jdbc;

    private final int MIN_PASSWORD_LENGTH = 8;

    // ------------------------------
    // Utility: redirect with params
    // ------------------------------
    private String getRedirectUrl(String search, String sortBy, String sortDir) {
        String finalSortBy = (sortBy != null && !sortBy.isBlank()) ? sortBy : "id";
        String finalSortDir = (sortDir != null && !sortDir.isBlank()) ? sortDir : "DESC";

        StringBuilder url = new StringBuilder("redirect:/users?");

        if (search != null && !search.isBlank()) {
            url.append("search=").append(search).append("&");
        }
        url.append("sortBy=").append(finalSortBy).append("&");
        url.append("sortDir=").append(finalSortDir);

        return url.toString();
    }

    // ------------------------------
    // Check if email is unique
    // ------------------------------
    private boolean isEmailUnique(String email, Long id) {
        String sql = "SELECT COUNT(*) FROM Users WHERE Email ILIKE ?";
        List<Object> params = new ArrayList<>();
        params.add(email);

        if (id != null) {
            sql += " AND UserID != ?";
            params.add(id);
        }
        return jdbc.queryForObject(sql, params.toArray(), Long.class) == 0;
    }

    // ------------------------------
    // List users / edit form
    // ------------------------------
    @GetMapping({"", "/edit/{id}"})
    public String list(
            @PathVariable(required = false) Long id,
            @RequestParam(required = false) String search,
            @RequestParam(required = false, defaultValue = "id") String sortBy,
            @RequestParam(required = false, defaultValue = "DESC") String sortDir,
            Model model) {

        String sortOrder = sortDir.equalsIgnoreCase("ASC") ? "ASC" : "DESC";
        String validatedSortBy = switch (sortBy.toLowerCase()) {
            case "firstname" -> "FirstName";
            case "lastname" -> "LastName";
            case "email" -> "Email";
            default -> "UserID";
        };

        String sql = "SELECT UserID, FirstName, LastName, Email FROM Users";
        List<Object> params = new ArrayList<>();

        if (search != null && !search.isBlank()) {
            sql += " WHERE FirstName ILIKE ? OR LastName ILIKE ? OR Email ILIKE ?";
            params.add("%" + search + "%");
            params.add("%" + search + "%");
            params.add("%" + search + "%");
        }

        sql += " ORDER BY " + validatedSortBy + " " + sortOrder;

        List<Map<String, Object>> users = jdbc.queryForList(sql, params.toArray());
        model.addAttribute("users", users);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDir", sortDir);

        // Подготовка объекта для формы
        User userForm = new User();
        if (id != null) {
            Map<String, Object> userToEdit = jdbc.queryForMap(
                    "SELECT UserID, FirstName, LastName, Email FROM Users WHERE UserID=?", id);
            userForm.setId(((Number) userToEdit.get("UserID")).longValue());
            userForm.setFirstName((String) userToEdit.get("FirstName"));
            userForm.setLastName((String) userToEdit.get("LastName"));
            userForm.setEmail((String) userToEdit.get("Email"));
        }
        model.addAttribute("user", userForm);

        return "users";
    }

    // ------------------------------
    // Save user (create/update)
    // ------------------------------
    @PostMapping("/save")
    public String save(@RequestParam(required = false) Long id,
                       @RequestParam String firstName,
                       @RequestParam String lastName,
                       @RequestParam String email,
                       @RequestParam(required = false) String password,
                       @RequestParam(required = false) String search,
                       @RequestParam(defaultValue = "id") String sortBy,
                       @RequestParam(defaultValue = "DESC") String sortDir,
                       Model model) {

        List<String> errors = new ArrayList<>();

        if (!isEmailUnique(email, id)) {
            errors.add("Пользователь с таким Email уже зарегистрирован.");
        }

        boolean passwordRequired = (id == null);
        boolean passwordProvided = (password != null && !password.isBlank());

        if (passwordRequired || passwordProvided) {
            if (!passwordProvided || password.length() < MIN_PASSWORD_LENGTH) {
                errors.add("Пароль должен содержать минимум " + MIN_PASSWORD_LENGTH + " символов.");
            }
        }

        if (!errors.isEmpty()) {
            model.addAttribute("errors", errors);

            User errorUser = new User();
            errorUser.setId(id);
            errorUser.setFirstName(firstName);
            errorUser.setLastName(lastName);
            errorUser.setEmail(email);
            model.addAttribute("user", errorUser);

            return list(id, search, sortBy, sortDir, model);
        }

        if (id != null) {
            if (passwordProvided) {
                jdbc.update("UPDATE Users SET FirstName=?, LastName=?, Email=?, Password=? WHERE UserID=?",
                        firstName, lastName, email, password, id);
            } else {
                jdbc.update("UPDATE Users SET FirstName=?, LastName=?, Email=? WHERE UserID=?",
                        firstName, lastName, email, id);
            }
        } else {
            jdbc.update("INSERT INTO Users (FirstName, LastName, Email, Password) VALUES (?, ?, ?, ?)",
                    firstName, lastName, email, password);
        }

        return getRedirectUrl(search, sortBy, sortDir);
    }

    // ------------------------------
    // Delete user
    // ------------------------------
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id,
                         @RequestParam(required = false) String search,
                         @RequestParam(defaultValue = "id") String sortBy,
                         @RequestParam(defaultValue = "DESC") String sortDir) {

        jdbc.update("DELETE FROM Users WHERE UserID=?", id);

        return getRedirectUrl(search, sortBy, sortDir);
    }
}
