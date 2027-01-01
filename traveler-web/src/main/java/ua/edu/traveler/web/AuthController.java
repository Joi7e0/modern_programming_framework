package ua.edu.traveler.web;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import ua.edu.traveler.service.UserService;
import ua.edu.traveler.service.error.BusinessRuleException;
import ua.edu.traveler.web.form.RegisterForm;

@Controller
class AuthController {

    private final UserService users;

    AuthController(UserService users) {
        this.users = users;
    }

    @GetMapping("/login")
    String login() {
        return "auth/login";
    }

    @GetMapping("/register")
    String registerForm(@ModelAttribute("form") RegisterForm form) {
        return "auth/register";
    }

    @PostMapping("/register")
    String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult errors) {
        if (!errors.hasErrors()) {
            try {
                users.register(form.getUsername(), form.getPassword());
                return "redirect:/login?registered";
            } catch (BusinessRuleException e) {
                errors.rejectValue("username", "taken", e.getMessage());
            }
        }
        return "auth/register";
    }
}
