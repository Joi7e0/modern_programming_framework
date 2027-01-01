package ua.edu.traveler.web;

import java.util.UUID;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ua.edu.traveler.domain.Role;
import ua.edu.traveler.service.PlanService;
import ua.edu.traveler.service.StatisticsService;
import ua.edu.traveler.service.UserService;
import ua.edu.traveler.service.Viewer;
import ua.edu.traveler.web.security.AppUserPrincipal;
import ua.edu.traveler.web.security.UserSessions;

/** Адміністрування; роль ADMIN для /admin/** вимагає SecurityConfig. */
@Controller
@RequestMapping("/admin")
class AdminController {

    private final StatisticsService statistics;
    private final UserService users;
    private final PlanService plans;
    private final UserSessions sessions;

    AdminController(StatisticsService statistics, UserService users, PlanService plans, UserSessions sessions) {
        this.statistics = statistics;
        this.users = users;
        this.plans = plans;
        this.sessions = sessions;
    }

    @ModelAttribute("viewer")
    Viewer viewer(@AuthenticationPrincipal AppUserPrincipal principal) {
        return AppUserPrincipal.viewer(principal);
    }

    @GetMapping
    String dashboard(Model model) {
        model.addAttribute("stats", statistics.collect());
        return "admin/dashboard";
    }

    @GetMapping("/users")
    String users(Model model) {
        model.addAttribute("users", users.all());
        return "admin/users";
    }

    @PostMapping("/users/{id}/enabled")
    String setEnabled(@PathVariable UUID id, @RequestParam boolean value,
                      @ModelAttribute(name = "viewer", binding = false) Viewer viewer, RedirectAttributes redirect) {
        users.setEnabled(id, value, viewer);
        sessions.expireAll(id);
        redirect.addFlashAttribute("message", value ? "Користувача розблоковано" : "Користувача заблоковано");
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/role")
    String setRole(@PathVariable UUID id, @RequestParam Role value,
                   @ModelAttribute(name = "viewer", binding = false) Viewer viewer, RedirectAttributes redirect) {
        users.setRole(id, value, viewer);
        sessions.expireAll(id);
        redirect.addFlashAttribute("message", "Роль змінено");
        return "redirect:/admin/users";
    }

    @GetMapping("/plans")
    String plans(@RequestParam(defaultValue = "0") int page, Model model) {
        model.addAttribute("plans", plans.allPlans(page));
        return "admin/plans";
    }

    @PostMapping("/plans/{id}/hide")
    String hide(@PathVariable UUID id, @ModelAttribute(name = "viewer", binding = false) Viewer viewer, RedirectAttributes redirect) {
        plans.hideFromCatalog(id, viewer);
        redirect.addFlashAttribute("message", "План приховано з каталогу");
        return "redirect:/admin/plans";
    }

    @PostMapping("/plans/{id}/allow")
    String allow(@PathVariable UUID id, @ModelAttribute(name = "viewer", binding = false) Viewer viewer, RedirectAttributes redirect) {
        plans.allowPublishing(id, viewer);
        redirect.addFlashAttribute("message", "Автор знову може опублікувати план");
        return "redirect:/admin/plans";
    }

    @PostMapping("/plans/{id}/delete")
    String delete(@PathVariable UUID id, @ModelAttribute(name = "viewer", binding = false) Viewer viewer, RedirectAttributes redirect) {
        plans.delete(id, viewer);
        redirect.addFlashAttribute("message", "План видалено");
        return "redirect:/admin/plans";
    }
}
