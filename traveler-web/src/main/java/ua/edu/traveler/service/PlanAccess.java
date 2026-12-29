package ua.edu.traveler.service;

import java.util.UUID;
import org.springframework.stereotype.Component;
import ua.edu.traveler.domain.TravelPlan;
import ua.edu.traveler.repository.TravelPlanRepository;
import ua.edu.traveler.service.error.ForbiddenOperationException;
import ua.edu.traveler.service.error.NotFoundException;

/** Єдине місце з правилами доступу до плану. */
@Component
public class PlanAccess {

    private final TravelPlanRepository plans;

    PlanAccess(TravelPlanRepository plans) {
        this.plans = plans;
    }

    public boolean canView(TravelPlan plan, Viewer viewer) {
        return plan.isPublicPlan() || canEdit(plan, viewer);
    }

    public boolean canEdit(TravelPlan plan, Viewer viewer) {
        return viewer.admin() || viewer.owns(plan.getOwner().getId());
    }

    TravelPlan forView(UUID id, Viewer viewer) {
        return plans.findWithOwnerById(id)
                .filter(plan -> canView(plan, viewer))
                .orElseThrow(PlanAccess::notFound);
    }

    TravelPlan forEdit(UUID id, Viewer viewer) {
        TravelPlan plan = forView(id, viewer);
        requireEdit(plan, viewer);
        return plan;
    }

    /** Те саме, що forEdit, але рядок плану заблоковано до кінця транзакції. */
    TravelPlan forRouteChange(UUID id, Viewer viewer) {
        TravelPlan plan = plans.lockById(id)
                .filter(p -> canView(p, viewer))
                .orElseThrow(PlanAccess::notFound);
        requireEdit(plan, viewer);
        return plan;
    }

    private void requireEdit(TravelPlan plan, Viewer viewer) {
        if (!canEdit(plan, viewer)) {
            throw new ForbiddenOperationException("Змінювати план може лише його власник або адміністратор");
        }
    }

    // приватний чужий план не відрізняється від неіснуючого
    private static NotFoundException notFound() {
        return new NotFoundException("План подорожі не знайдено");
    }
}
