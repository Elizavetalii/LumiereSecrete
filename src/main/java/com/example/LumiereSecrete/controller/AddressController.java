package com.example.LumiereSecrete.controller;

import com.example.LumiereSecrete.model.Address;
import com.example.LumiereSecrete.model.User;
import com.example.LumiereSecrete.service.AddressService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/addresses")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @GetMapping({"", "/edit/{id}"})
    public String list(@PathVariable(required = false) Long id, Model model) {
        model.addAttribute("addresses", addressService.findAll());
        model.addAttribute("user", new User());
        if (!model.containsAttribute("address")) {
            if (id != null) {
                Address existing = addressService.findById(id);
                model.addAttribute("address", existing);
            } else {
                model.addAttribute("address", addressService.getNewForm());
            }
        }

        return "addresses";
    }

    @PostMapping("/save")
    public String save(@Valid @ModelAttribute("address") Address address,
                       BindingResult bindingResult,
                       Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("addresses", addressService.findAll());
            return "addresses";
        }

        addressService.save(address);
        return "redirect:/addresses";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        addressService.delete(id);
        return "redirect:/addresses";
    }
    @PostMapping("/delete-multiple")
    public String deleteMultiple(@RequestParam(value = "ids", required = false) List<Long> ids,
                                 RedirectAttributes redirectAttributes) {

        if (ids == null || ids.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Не выбрано ни одного адреса для удаления.");
            return "redirect:/addresses";
        }

        int deletedCount = 0;
        StringBuilder blocked = new StringBuilder();

        for (Long id : ids) {
            try {
                addressService.delete(id);
                deletedCount++;
            } catch (IllegalStateException e) {
                blocked.append("\n• ").append(e.getMessage());
            }
        }

        if (deletedCount > 0)
            redirectAttributes.addFlashAttribute("success", "Удалено адресов: " + deletedCount);
        if (blocked.length() > 0)
            redirectAttributes.addFlashAttribute("error", "Не удалось удалить:\n" + blocked);

        return "redirect:/addresses";
    }

}
