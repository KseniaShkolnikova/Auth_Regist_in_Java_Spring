package com.example.springmodels.controllers;

import com.example.springmodels.models.ModelUser;
import com.example.springmodels.models.RoleEnum;
import com.example.springmodels.repos.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.Collections;
import java.util.regex.Pattern;

@Controller
public class RegistrationController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/registration")
    public String regView() {
        return "registration";
    }

    @PostMapping("/registration")
    public String reg(ModelUser user, String confirmPassword, Model model) {
        if (user.getPassword().length() < 6) {
            model.addAttribute("error", "Пароль должен содержать минимум 6 символов");
            return "registration";
        }

        if (!user.getPassword().equals(confirmPassword)) {
            model.addAttribute("error", "Пароли не совпадают");
            return "registration";
        }

        if (!Pattern.compile(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?].*").matcher(user.getPassword()).find()) {
            model.addAttribute("error", "Пароль должен содержать хотя бы один специальный символ");
            return "registration";
        }

        if (userRepository.existsByUsername(user.getUsername())) {
            model.addAttribute("error", "Пользователь с таким логином уже существует");
            return "registration";
        }

        user.setActive(true);
        user.setRoles(Collections.singleton(RoleEnum.CLIENT));
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);

        model.addAttribute("message", "Регистрация прошла успешно! Теперь вы можете войти.");
        return "redirect:/login";
    }
}