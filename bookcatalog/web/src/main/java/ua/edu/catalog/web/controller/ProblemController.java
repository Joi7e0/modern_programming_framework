package ua.edu.catalog.web.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Лаба 10: сторінка помилки після редиректу з PageExceptionHandler (шаблон templates/error.html).
 * Відповідь отримує початковий код (400 / 404), щоб браузер і тести бачили справжній статус.
 */
@Controller
public class ProblemController {

    @GetMapping("/problem")
    public String problem(Model model, HttpServletResponse response) {
        if (!(model.getAttribute("status") instanceof Integer status)) {
            return "redirect:/books"; // відкрили /problem напряму, без помилки
        }
        response.setStatus(status);
        return "error";
    }
}
