package ua.edu.traveler.web;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ua.edu.traveler.service.PlanService;
import ua.edu.traveler.service.Viewer;
import ua.edu.traveler.service.error.BusinessRuleException;
import ua.edu.traveler.service.error.ConcurrentEditException;
import ua.edu.traveler.web.form.PlanForm;
import ua.edu.traveler.web.form.SearchForm;
import ua.edu.traveler.web.security.AppUserPrincipal;

@Controller
class PlansController {

    private final PlanService plans;

    PlansController(PlanService plans) {
        this.plans = plans;
    }

    @ModelAttribute("viewer")
    Viewer viewer(@AuthenticationPrincipal AppUserPrincipal principal) {
        return AppUserPrincipal.viewer(principal);
    }

    @GetMapping("/")
    String home() {
        return "redirect:/plans";
    }

    @GetMapping("/plans")
    String catalog(@Valid @ModelAttribute("search") SearchForm search, BindingResult errors,
                   @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("plans", errors.hasErrors() ? Page.empty() : plans.searchPublic(search.toFilter(), page));
        return "plans/catalog";
    }

    @GetMapping("/my/plans")
    String own(@ModelAttribute(name = "viewer", binding = false) Viewer viewer, @RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("plans", plans.ownPlans(viewer, page));
        return "plans/own";
    }

    @GetMapping("/plans/{id}")
    String view(@PathVariable UUID id, @ModelAttribute(name = "viewer", binding = false) Viewer viewer, Model model) {
        model.addAttribute("details", plans.details(id, viewer));
        return "plans/view";
    }

    @GetMapping("/plans/new")
    String createForm(Model model) {
        model.addAttribute("form", new PlanForm());
        return "plans/form";
    }

    @PostMapping("/plans")
    String create(@Valid @ModelAttribute("form") PlanForm form, BindingResult errors,
                  @ModelAttribute(name = "viewer", binding = false) Viewer viewer, RedirectAttributes redirect) {
        if (errors.hasErrors()) {
            return "plans/form";
        }
        UUID id = plans.create(form.toData(), viewer);
        redirect.addFlashAttribute("message", "План створено. Тепер додайте точки маршруту.");
        return "redirect:/plans/" + id;
    }

    @GetMapping("/plans/{id}/edit")
    String editForm(@PathVariable UUID id, @ModelAttribute(name = "viewer", binding = false) Viewer viewer, Model model) {
        model.addAttribute("form", PlanForm.of(plans.forEdit(id, viewer)));
        model.addAttribute("planId", id);
        return "plans/form";
    }

    @PostMapping("/plans/{id}")
    String update(@PathVariable UUID id, @Valid @ModelAttribute("form") PlanForm form, BindingResult errors,
                  @ModelAttribute(name = "viewer", binding = false) Viewer viewer, Model model, HttpServletResponse response,
                  RedirectAttributes redirect) {
        if (!errors.hasErrors()) {
            try {
                plans.update(id, form.getVersion(), form.toData(), viewer);
                redirect.addFlashAttribute("message", "Зміни збережено");
                return "redirect:/plans/" + id;
            } catch (ConcurrentEditException e) {
                response.setStatus(HttpStatus.CONFLICT.value());
                model.addAttribute("conflict", e.getMessage());
            } catch (BusinessRuleException e) {
                errors.rejectValue("publicPlan", "hidden", e.getMessage());
            }
        }
        model.addAttribute("planId", id);
        return "plans/form";
    }

    @PostMapping("/plans/{id}/delete")
    String delete(@PathVariable UUID id, @ModelAttribute(name = "viewer", binding = false) Viewer viewer, RedirectAttributes redirect) {
        plans.delete(id, viewer);
        redirect.addFlashAttribute("message", "План видалено");
        return "redirect:/my/plans";
    }

    @PostMapping("/plans/{id}/copy")
    String copy(@PathVariable UUID id,
                @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                @ModelAttribute(name = "viewer", binding = false) Viewer viewer, RedirectAttributes redirect) {
        UUID copyId = plans.copy(id, startDate, viewer);
        redirect.addFlashAttribute("message", "План скопійовано у ваші плани. Копію бачите лише ви.");
        return "redirect:/plans/" + copyId;
    }
}
