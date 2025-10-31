package com.example.LumiereSecrete.controller;

import com.example.LumiereSecrete.dto.UserRegistrationDto;
import com.example.LumiereSecrete.model.User;
import com.example.LumiereSecrete.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginForm(Model model) {
        if (!model.containsAttribute("user")) {
            model.addAttribute("user", new UserRegistrationDto());
        }
        return "login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        if (!model.containsAttribute("user")) {
            model.addAttribute("user", new UserRegistrationDto());
        }
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("user") UserRegistrationDto registrationDto,
                               BindingResult result,
                               Model model) {

        User existingUser = userService.findByEmail(registrationDto.getEmail());
        if (existingUser != null) {
            result.rejectValue("email", null, "Пользователь с таким email уже существует!");
        }

        if (result.hasErrors()) {
            return "register";
        }

        userService.save(registrationDto);

        User newUser = userService.findByEmail(registrationDto.getEmail());

        var authorities = List.of(new SimpleGrantedAuthority("ROLE_USER"));
        Authentication auth = new UsernamePasswordAuthenticationToken(newUser, null, authorities);
        SecurityContextHolder.getContext().setAuthentication(auth);

        return "redirect:/catalog";
    }

    @GetMapping("/403")
    public String accessDenied() {
        return "error";
    }
}
