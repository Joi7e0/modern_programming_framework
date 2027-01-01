package ua.edu.traveler.service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.traveler.config.TravelerProperties;
import ua.edu.traveler.domain.Location;
import ua.edu.traveler.domain.TravelPlan;
import ua.edu.traveler.repository.AppUserRepository;
import ua.edu.traveler.repository.LocationRepository;
import ua.edu.traveler.repository.PlanSpecifications;
import ua.edu.traveler.repository.TravelPlanRepository;
import ua.edu.traveler.service.error.BusinessRuleException;
import ua.edu.traveler.service.error.ConcurrentEditException;
import ua.edu.traveler.service.error.ForbiddenOperationException;

@Service
@Transactional(readOnly = true)
public class PlanService {

    private static final Logger log = LoggerFactory.getLogger(PlanService.class);

    private final TravelPlanRepository plans;
    private final LocationRepository locations;
    private final AppUserRepository users;
    private final PlanAccess access;
    private final RouteAnalyzer analyzer;
    private final ZoneId zone;
    private final int pageSize;

    PlanService(TravelPlanRepository plans, LocationRepository locations, AppUserRepository users,
                PlanAccess access, RouteAnalyzer analyzer, TravelerProperties properties) {
        this.plans = plans;
        this.locations = locations;
        this.users = users;
        this.access = access;
        this.analyzer = analyzer;
        this.zone = properties.zone();
        this.pageSize = properties.pageSize();
    }

    /** План разом з маршрутом, підрахунками й правами поточного користувача. */
    public record PlanDetails(TravelPlan plan, Route route, boolean editable) {
    }

    /** Каталог: лише публічні плани. */
    public Page<TravelPlan> searchPublic(PlanFilter filter, int page) {
        List<Specification<TravelPlan>> conditions = new ArrayList<>();
        conditions.add(PlanSpecifications.isPublic());
        if (filter.text() != null) {
            conditions.add(PlanSpecifications.containsText(filter.text()));
        }
        if (filter.from() != null) {
            conditions.add(PlanSpecifications.endsOnOrAfter(filter.from()));
        }
        if (filter.to() != null) {
            conditions.add(PlanSpecifications.startsOnOrBefore(filter.to()));
        }
        if (filter.currency() != null) {
            conditions.add(PlanSpecifications.inCurrency(filter.currency()));
        }
        if (filter.maxBudget() != null) {
            conditions.add(PlanSpecifications.budgetUpTo(filter.maxBudget()));
        }
        Sort sort = switch (filter.order()) {
            case NEWEST -> Sort.by(Sort.Direction.DESC, "updatedAt");
            case START_DATE -> Sort.by("startDate");
            case TITLE -> Sort.by("title");
        };
        return plans.findAll(Specification.allOf(conditions), pageRequest(page, sort));
    }

    public Page<TravelPlan> ownPlans(Viewer viewer, int page) {
        return plans.findAll(PlanSpecifications.ownedBy(viewer.id()), pageRequest(page, newestFirst()));
    }

    /** Для модерації: плани всіх користувачів, також приватні. */
    public Page<TravelPlan> allPlans(int page) {
        return plans.findAll(Specification.allOf(List.of()), pageRequest(page, newestFirst()));
    }

    public PlanDetails details(UUID id, Viewer viewer) {
        TravelPlan plan = access.forView(id, viewer);
        Route route = analyzer.analyze(plan, locations.findByPlanIdOrderByVisitOrder(id));
        return new PlanDetails(plan, route, access.canEdit(plan, viewer));
    }

    public TravelPlan forEdit(UUID id, Viewer viewer) {
        return access.forEdit(id, viewer);
    }

    @Transactional
    public UUID create(PlanData data, Viewer viewer) {
        TravelPlan plan = new TravelPlan(users.getReferenceById(viewer.id()));
        apply(plan, data);
        UUID id = plans.save(plan).getId();
        log.info("Створено план {} користувачем {}", id, viewer.id());
        return id;
    }

    /** @param expectedVersion версія, яку користувач бачив, коли відкрив форму */
    @Transactional
    public void update(UUID id, int expectedVersion, PlanData data, Viewer viewer) {
        TravelPlan plan = access.forEdit(id, viewer);
        if (plan.getVersion() != expectedVersion) {
            log.warn("Конфлікт версій плану {}: у формі {}, у БД {}", id, expectedVersion, plan.getVersion());
            throw new ConcurrentEditException();
        }
        if (data.publicPlan() && plan.isHiddenByAdmin()) {
            if (!viewer.admin()) {
                throw new BusinessRuleException("План приховав адміністратор, тому опублікувати його не можна");
            }
            plan.setHiddenByAdmin(false);
        }
        apply(plan, data);
        try {
            plans.saveAndFlush(plan);
        } catch (ObjectOptimisticLockingFailureException e) {
            log.warn("Одночасне оновлення плану {}", id);
            throw new ConcurrentEditException();
        }
        log.info("Оновлено план {} користувачем {}", id, viewer.id());
    }

    @Transactional
    public void delete(UUID id, Viewer viewer) {
        plans.delete(access.forEdit(id, viewer));
        log.info("Видалено план {} користувачем {}", id, viewer.id());
    }

    /**
     * Копіює доступний план разом із маршрутом у плани поточного користувача. Копія завжди приватна.
     * Якщо задано нову дату початку, усі дати зсуваються на ту саму кількість днів.
     */
    @Transactional
    public UUID copy(UUID sourceId, LocalDate newStart, Viewer viewer) {
        TravelPlan source = access.forView(sourceId, viewer);
        List<Location> route = locations.findByPlanIdOrderByVisitOrder(sourceId);
        LocalDate oldStart = source.getStartDate() != null ? source.getStartDate() : firstArrival(route);
        long shift = newStart != null && oldStart != null ? ChronoUnit.DAYS.between(oldStart, newStart) : 0;

        TravelPlan copy = new TravelPlan(users.getReferenceById(viewer.id()));
        copy.setTitle(source.getTitle());
        copy.setDescription(source.getDescription());
        copy.setStartDate(newStart != null ? newStart : source.getStartDate());
        copy.setEndDate(source.getEndDate() == null ? null : source.getEndDate().plusDays(shift));
        copy.setBudget(source.getBudget());
        copy.setCurrency(source.getCurrency());
        copy.setPublicPlan(false);
        // інакше автор обійшов би модерацію копією
        copy.setHiddenByAdmin(source.isHiddenByAdmin());
        // зсунути кінець нема від чого або він опинився б раніше початку (дати оригіналу суперечили одна одній)
        if (newStart != null && copy.getEndDate() != null
                && (oldStart == null || copy.getEndDate().isBefore(newStart))) {
            copy.setEndDate(null);
        }
        plans.save(copy);

        int order = 1;
        for (Location point : route) {
            Location target = new Location(copy, order++);
            target.setName(point.getName());
            target.setAddress(point.getAddress());
            target.setLatitude(point.getLatitude());
            target.setLongitude(point.getLongitude());
            target.setArrival(shift(point.getArrival(), shift));
            target.setDeparture(notBefore(target.getArrival(), shift(point.getDeparture(), shift)));
            target.setBudget(point.getBudget());
            target.setNotes(point.getNotes());
            locations.save(target);
        }
        log.info("Скопійовано план {} -> {} користувачем {}, точок: {}", sourceId, copy.getId(), viewer.id(), route.size());
        return copy.getId();
    }

    /** Модерація: прибирає план з каталогу. Власник і далі його бачить, але знову опублікувати не може. */
    @Transactional
    public void hideFromCatalog(UUID id, Viewer viewer) {
        requireAdmin(viewer);
        TravelPlan plan = access.forEdit(id, viewer);
        plan.setPublicPlan(false);
        plan.setHiddenByAdmin(true);
        log.info("План {} приховано з каталогу адміністратором {}", id, viewer.id());
    }

    /** Знімає заборону. У каталог план повертає сам автор. */
    @Transactional
    public void allowPublishing(UUID id, Viewer viewer) {
        requireAdmin(viewer);
        access.forEdit(id, viewer).setHiddenByAdmin(false);
        log.info("Публікацію плану {} дозволено адміністратором {}", id, viewer.id());
    }

    private static void requireAdmin(Viewer viewer) {
        if (!viewer.admin()) {
            throw new ForbiddenOperationException("Модерувати плани може лише адміністратор");
        }
    }

    private void apply(TravelPlan plan, PlanData data) {
        plan.setTitle(data.title());
        plan.setDescription(data.description());
        plan.setStartDate(data.startDate());
        plan.setEndDate(data.endDate());
        plan.setBudget(data.budget());
        plan.setCurrency(data.currency());
        plan.setPublicPlan(data.publicPlan());
    }

    private LocalDate firstArrival(List<Location> route) {
        return route.stream().map(Location::getArrival).filter(Objects::nonNull)
                .min(Instant::compareTo).map(i -> i.atZone(zone).toLocalDate()).orElse(null);
    }

    // через місцевий час: 10:00 лишається 10:00 і після переходу на літній час
    private Instant shift(Instant time, long days) {
        return time == null ? null : time.atZone(zone).plusDays(days).toInstant();
    }

    // година, якої немає через перехід на літній час, зсувається вперед і може обігнати відбуття
    private static Instant notBefore(Instant arrival, Instant departure) {
        return arrival != null && departure != null && departure.isBefore(arrival) ? arrival : departure;
    }

    private PageRequest pageRequest(int page, Sort sort) {
        // Hibernate приймає зміщення лише в межах int
        int lastPage = Integer.MAX_VALUE / pageSize - 1;
        return PageRequest.of(Math.clamp(page, 0, lastPage), pageSize, sort.and(Sort.by("id")));
    }

    private static Sort newestFirst() {
        return Sort.by(Sort.Direction.DESC, "updatedAt");
    }
}
