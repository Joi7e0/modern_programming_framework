package ua.edu.traveler.web;

import java.util.List;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import ua.edu.traveler.web.form.RegisterForm;

/** Спільне для всіх форм: обрізання пробілів і список валют. */
@ControllerAdvice
class WebDefaults {

    @InitBinder
    void trimStrings(WebDataBinder binder) {
        // пароль зберігаємо саме таким, як його введено
        if (!(binder.getTarget() instanceof RegisterForm)) {
            binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
        }
    }

    @ModelAttribute("currencies")
    List<String> currencies() {
        return List.of("UAH", "EUR", "USD", "PLN", "GBP");
    }
}
