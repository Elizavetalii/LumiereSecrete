/*package com.example.LumiereSecrete.api;
import com.example.LumiereSecrete.dto.UserRegistrationDto;
import com.example.LumiereSecrete.model.User;
import com.example.LumiereSecrete.service.ProductService;
import com.example.LumiereSecrete.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;


@RestController
@RequestMapping("/api/users")
public class UserRestController {

    private final UserService userService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<User>> getAllUsers() {
        // Просто возвращаем Entity - они уже имеют @JsonIgnore где нужно
        return ResponseEntity.ok(userService.findAllUsers());
    }

    @GetMapping("/{id}")
    public ResponseEntity<User> getUser(@PathVariable Long id) {
        return ResponseEntity.ok(userService.findById(id));
    }

    // Для регистрации можно использовать существующий UserRegistrationDto
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody UserRegistrationDto registrationDto) {
        userService.save(registrationDto);
        return ResponseEntity.ok().build();
    }
}
*/
