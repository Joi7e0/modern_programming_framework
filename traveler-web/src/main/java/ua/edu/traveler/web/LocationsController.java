package ua.edu.traveler.web;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ua.edu.traveler.config.TravelerProperties;
import ua.edu.traveler.service.LocationService;
import ua.edu.traveler.service.LocationService.Direction;
import ua.edu.traveler.service.PlanService;
import ua.edu.traveler.service.Viewer;
import ua.edu.traveler.service.error.ConcurrentEditException;
import ua.edu.traveler.web.form.LocationForm;
import ua.edu.traveler.web.security.AppUserPrincipal;

@Controller
@RequestMapping("/plans/{planId}/locations")
class LocationsController {

    private final LocationService locations;
    private final PlanService plans;
    private final ZoneId zone;

    LocationsController(LocationService locations, PlanService plans, TravelerProperties properties) {
        this.locations = locations;
        this.plans = plans;
        this.zone = properties.zone();
    }

    @ModelAttribute("viewer")
    Viewer viewer(@AuthenticationPrincipal AppUserPrincipal principal) {
        return AppUserPrincipal.viewer(principal);
    }

    @GetMapping("/new")
    String createForm(@PathVariable UUID planId, @ModelAttribute(name = "viewer", binding = false) Viewer viewer, Model model) {
        plans.forEdit(planId, viewer);
        model.addAttribute("form", new LocationForm());
        return "locations/form";
    }

    @PostMapping
    String create(@PathVariable UUID planId, @Valid @ModelAttribute("form") LocationForm form, BindingResult errors,
                  @ModelAttribute(name = "viewer", binding = false) Viewer viewer, RedirectAttributes redirect) {
        rejectSkippedHour(form, errors);
        if (errors.hasErrors()) {
            return "locations/form";
        }
        locations.add(planId, form.toData(), viewer);
        redirect.addFlashAttribute("message", "Точку додано в кінець маршруту");
        return "redirect:/plans/" + planId;
    }

    @GetMapping("/{id}/edit")
    String editForm(@PathVariable UUID planId, @PathVariable UUID id,
                    @ModelAttribute(name = "viewer", binding = false) Viewer viewer, Model model) {
        model.addAttribute("form", LocationForm.of(locations.forEdit(planId, id, viewer)));
        model.addAttribute("locationId", id);
        return "locations/form";
    }

    @PostMapping("/{id}")
    String update(@PathVariable UUID planId, @PathVariable UUID id,
                  @Valid @ModelAttribute("form") LocationForm form, BindingResult errors,
                  @ModelAttribute(name = "viewer", binding = false) Viewer viewer, Model model, HttpServletResponse response,
                  RedirectAttributes redirect) {
        rejectSkippedHour(form, errors);
        if (!errors.hasErrors()) {
            try {
                locations.update(planId, id, form.getVersion(), form.toData(), viewer);
                redirect.addFlashAttribute("message", "Точку оновлено");
                return "redirect:/plans/" + planId;
            } catch (ConcurrentEditException e) {
                response.setStatus(HttpStatus.CONFLICT.value());
                model.addAttribute("conflict", e.getMessage());
            }
        }
        model.addAttribute("locationId", id);
        return "locations/form";
    }

    @PostMapping("/{id}/move")
    String move(@PathVariable UUID planId, @PathVariable UUID id, @RequestParam Direction direction,
                @ModelAttribute(name = "viewer", binding = false) Viewer viewer) {
        locations.move(planId, id, direction, viewer);
        return "redirect:/plans/" + planId;
    }

    @PostMapping("/{id}/delete")
    String delete(@PathVariable UUID planId, @PathVariable UUID id,
                  @ModelAttribute(name = "viewer", binding = false) Viewer viewer, RedirectAttributes redirect) {
        locations.delete(planId, id, viewer);
        redirect.addFlashAttribute("message", "Точку видалено");
        return "redirect:/plans/" + planId;
    }

    /** Навесні годинник переводять уперед, тому однієї години цього дня не існує. */
    private void rejectSkippedHour(LocationForm form, BindingResult errors) {
        rejectSkippedHour("arrival", form.getArrival(), errors);
        rejectSkippedHour("departure", form.getDeparture(), errors);
    }

    private void rejectSkippedHour(String field, LocalDateTime time, BindingResult errors) {
        if (time != null && zone.getRules().getValidOffsets(time).isEmpty()) {
            errors.rejectValue(field, "skipped", "Такого часу немає: годинник переводять на літній час");
        }
    }
}
