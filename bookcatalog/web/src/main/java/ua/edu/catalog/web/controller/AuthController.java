package ua.edu.catalog.web.controller;

import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import ua.edu.catalog.core.error.BusinessRuleException;
import ua.edu.catalog.core.error.ValidationException;
import ua.edu.catalog.core.model.User;
import ua.edu.catalog.core.service.UserService;
import ua.edu.catalog.web.form.RegisterForm;

/**
 * Лаба 9: сторінки входу і реєстрації. POST /login і POST /logout обробляє сам Spring Security,
 * тут лише показуємо форму входу (templates/auth/login.html) і реєструємо нових користувачів.
 */
@Controller
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    private final UserService users;

    public AuthController(UserService users) {
        this.users = users;
    }

    /** GET /login -> auth/login.html; параметри ?error, ?logout, ?registered показують повідомлення. */
    @GetMapping("/login")
    public String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("registerForm", new RegisterForm());
        return "auth/register";
    }

    /** POST /register: пароль хешується в UserService (BCrypt), роль - USER. */
    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerForm") RegisterForm form, BindingResult result) {
        if (!result.hasFieldErrors("confirmPassword") && form.getPassword() != null
                && !form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "Mismatch.registerForm.confirmPassword");
        }
        if (result.hasErrors()) {
            return "auth/register";
        }
        try {
            User u = users.register(form.getUsername(), form.getPassword());
            log.info("User registered id={} username='{}' role={}", u.id(), u.username(), u.role());
        } catch (BusinessRuleException e) {
            result.rejectValue("username", "Taken.registerForm.username");
            return "auth/register";
        } catch (ValidationException e) {
            result.reject("register.invalid", e.getMessage());
            return "auth/register";
        }
        return "redirect:/login?registered";
    }
}
