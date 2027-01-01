package ua.edu.traveler.web.form;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;

public class RegisterForm {

    /** Обмеження BCrypt. */
    private static final int MAX_PASSWORD_BYTES = 72;

    @NotNull(message = "Вкажіть логін")
    @Pattern(regexp = "[A-Za-z0-9_]{3,30}", message = "3-30 символів: латинські літери, цифри, _")
    private String username;

    @NotBlank(message = "Вкажіть пароль")
    @Size(min = 8, message = "Пароль - щонайменше 8 символів")
    private String password;

    private String confirmation;

    @AssertTrue(message = "Паролі не збігаються")
    public boolean isPasswordConfirmed() {
        return password == null || password.equals(confirmation);
    }

    @AssertTrue(message = "Пароль задовгий")
    public boolean isPasswordFits() {
        return password == null || password.getBytes(StandardCharsets.UTF_8).length <= MAX_PASSWORD_BYTES;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getConfirmation() { return confirmation; }
    public void setConfirmation(String confirmation) { this.confirmation = confirmation; }
}
