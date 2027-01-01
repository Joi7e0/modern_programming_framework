package ua.edu.traveler.service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ua.edu.traveler.config.TravelerProperties;
import ua.edu.traveler.domain.Location;
import ua.edu.traveler.domain.TravelPlan;
import ua.edu.traveler.repository.LocationRepository;
import ua.edu.traveler.service.error.ConcurrentEditException;
import ua.edu.traveler.service.error.NotFoundException;

/** Точки маршруту. Усі зміни точок блокують план, тож номери точок не дублюються. */
@Service
@Transactional
public class LocationService {

    private static final Logger log = LoggerFactory.getLogger(LocationService.class);

    public enum Direction {
        UP, DOWN
    }

    private final LocationRepository locations;
    private final PlanAccess access;
    private final ZoneId zone;

    LocationService(LocationRepository locations, PlanAccess access, TravelerProperties properties) {
        this.locations = locations;
        this.access = access;
        this.zone = properties.zone();
    }

    /** Точка для форми редагування: поля з місцевим часом і версія, яку бачить користувач. */
    public record EditableLocation(LocationData data, int version) {
    }

    @Transactional(readOnly = true)
    public EditableLocation forEdit(UUID planId, UUID id, Viewer viewer) {
        access.forEdit(planId, viewer);
        Location l = find(planId, id);
        return new EditableLocation(new LocationData(l.getName(), l.getAddress(), l.getLatitude(), l.getLongitude(),
                local(l.getArrival()), local(l.getDeparture()), l.getBudget(), l.getNotes()), l.getVersion());
    }

    public void add(UUID planId, LocationData data, Viewer viewer) {
        TravelPlan plan = access.forRouteChange(planId, viewer);
        Location location = new Location(plan, locations.maxOrder(planId) + 1);
        apply(location, data);
        locations.save(location);
        log.info("До плану {} додано точку {} (№ {})", planId, location.getId(), location.getVisitOrder());
    }

    public void update(UUID planId, UUID id, int expectedVersion, LocationData data, Viewer viewer) {
        // блокування плану: інакше разом із полями записався б старий номер точки, яку саме переміщують
        access.forRouteChange(planId, viewer);
        Location location = find(planId, id);
        if (location.getVersion() != expectedVersion) {
            log.warn("Конфлікт версій точки {}: у формі {}, у БД {}", id, expectedVersion, location.getVersion());
            throw new ConcurrentEditException();
        }
        apply(location, data);
        try {
            locations.saveAndFlush(location);
        } catch (ObjectOptimisticLockingFailureException e) {
            log.warn("Одночасне оновлення точки {}", id);
            throw new ConcurrentEditException();
        }
        log.info("Оновлено точку {} плану {}", id, planId);
    }

    /** Міняє точку місцями з сусідньою; для крайньої точки нічого не робить. */
    public void move(UUID planId, UUID id, Direction direction, Viewer viewer) {
        access.forRouteChange(planId, viewer);
        int from = find(planId, id).getVisitOrder();
        int to = direction == Direction.UP ? from - 1 : from + 1;
        if (to < 1 || to > locations.maxOrder(planId)) {
            return;
        }
        locations.swapOrder(planId, from, to);
        log.info("Точку {} плану {} переміщено: {} -> {}", id, planId, from, to);
    }

    public void delete(UUID planId, UUID id, Viewer viewer) {
        access.forRouteChange(planId, viewer);
        Location location = find(planId, id);
        locations.delete(location);
        locations.closeGap(planId, location.getVisitOrder());
        log.info("Видалено точку {} плану {}", id, planId);
    }

    private Location find(UUID planId, UUID id) {
        return locations.findByIdAndPlanId(id, planId)
                .orElseThrow(() -> new NotFoundException("Точку маршруту не знайдено"));
    }

    private void apply(Location location, LocationData data) {
        location.setName(data.name());
        location.setAddress(data.address());
        location.setLatitude(data.latitude());
        location.setLongitude(data.longitude());
        location.setArrival(instant(data.arrival()));
        location.setDeparture(instant(data.departure()));
        location.setBudget(data.budget());
        location.setNotes(data.notes());
    }

    private Instant instant(LocalDateTime time) {
        return time == null ? null : time.atZone(zone).toInstant();
    }

    private LocalDateTime local(Instant time) {
        return time == null ? null : LocalDateTime.ofInstant(time, zone);
    }
}
