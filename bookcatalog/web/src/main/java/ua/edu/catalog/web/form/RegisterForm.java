package ua.edu.catalog.web.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ua.edu.catalog.core.service.UserService;

/** Лаба 9: форма реєстрації. Тексти помилок - з messages*.properties (NotBlank.registerForm.username тощо). */
public class RegisterForm {

    @NotBlank
    @Size(min = UserService.USERNAME_MIN, max = UserService.USERNAME_MAX)
    @Pattern(regexp = UserService.USERNAME_PATTERN)
    private String username;

    @NotBlank
    @Size(min = UserService.PASSWORD_MIN, max = UserService.PASSWORD_MAX)
    private String password;

    @NotBlank
    private String confirmPassword;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}
