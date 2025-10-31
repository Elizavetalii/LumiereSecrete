package com.example.LumiereSecrete.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.Data; // <<< Обязательно для генерации геттеров/сеттеров

@Data // <<< ДОБАВЛЯЕМ ЭТУ АННОТАЦИЮ
public class UserRegistrationDto {

    // Обязательно, чтобы имена полей соответствовали тем, которые вы используете:

    @NotEmpty(message = "Имя обязательно.")
    private String firstName;

    @NotEmpty(message = "Фамилия обязательна.")
    private String lastName;

    @NotEmpty(message = "Email обязателен.")
    @Email(message = "Некорректный формат email.")
    private String email;

    @NotEmpty(message = "Пароль обязателен.")
    @Pattern(regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=\\S+$).{8,20}$",
            message = "Пароль должен быть от 8 до 20 символов и содержать хотя бы одну цифру, одну заглавную и одну строчную букву.")
    private String password;
}