package com.phonebook;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    @GetMapping("/login")
    public String login(@RequestParam(required = false) String error,
                        @RequestParam(required = false) String logout,
                        Model model) {
        if (error != null) {
            model.addAttribute("error", "Неверное имя пользователя или пароль");
        }
        if (logout != null) {
            model.addAttribute("message", "Вы успешно вышли из системы");
        }
        return "login";
    }

    @GetMapping("/register")
    public String registerForm() {
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String username,
                           @RequestParam String password,
                           @RequestParam String email,
                           @RequestParam String lastName,
                           @RequestParam String firstName,
                           @RequestParam(required = false) String middleName,
                           @RequestParam String phone,
                           @RequestParam(required = false) String status,
                           Model model) {
        if (userService.registerUser(username, password, email, lastName, firstName, middleName, phone)) {
            if (status != null && !status.trim().isEmpty()) {
                User user = userService.getUserByUsername(username);
                user.setStatus(status);
                userService.updateUserStatus(username, status);
            }

            model.addAttribute("success", "Регистрация успешна! Теперь вы можете войти.");
            return "login";
        } else {
            model.addAttribute("error", "Пользователь с таким именем уже существует");
            model.addAttribute("username", username);
            model.addAttribute("email", email);
            model.addAttribute("lastName", lastName);
            model.addAttribute("firstName", firstName);
            model.addAttribute("middleName", middleName);
            model.addAttribute("phone", phone);
            model.addAttribute("status", status);
            return "register";
        }
    }
}