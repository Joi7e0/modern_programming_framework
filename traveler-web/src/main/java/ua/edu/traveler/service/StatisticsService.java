package ua.edu.traveler.service;

import java.util.List;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.traveler.repository.AppUserRepository;
import ua.edu.traveler.repository.LocationRepository;
import ua.edu.traveler.repository.LocationRepository.PopularLocation;
import ua.edu.traveler.repository.TravelPlanRepository;
import ua.edu.traveler.repository.TravelPlanRepository.CurrencyStat;

/** Зведені показники для адміністратора. */
@Service
@Transactional(readOnly = true)
public class StatisticsService {

    private static final int TOP_LOCATIONS = 5;

    private final AppUserRepository users;
    private final TravelPlanRepository plans;
    private final LocationRepository locations;

    StatisticsService(AppUserRepository users, TravelPlanRepository plans, LocationRepository locations) {
        this.users = users;
        this.plans = plans;
        this.locations = locations;
    }

    public record Statistics(long users, long blockedUsers, long plans, long publicPlans, long locations,
                             List<CurrencyStat> budgets, List<PopularLocation> popular) {
    }

    public Statistics collect() {
        return new Statistics(users.count(), users.countByEnabledFalse(), plans.count(), plans.countByPublicPlanTrue(),
                locations.count(), plans.budgetsByCurrency(), locations.popularInPublicPlans(Limit.of(TOP_LOCATIONS)));
    }
}
