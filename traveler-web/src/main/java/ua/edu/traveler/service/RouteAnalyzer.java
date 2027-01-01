package ua.edu.traveler.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;
import ua.edu.traveler.config.TravelerProperties;
import ua.edu.traveler.domain.Location;
import ua.edu.traveler.domain.TravelPlan;

/** Рахує відстань і витрати маршруту та шукає в ньому суперечності. */
@Component
public class RouteAnalyzer {

    private static final double EARTH_RADIUS_KM = 6371.0;

    private final ZoneId zone;

    RouteAnalyzer(TravelerProperties properties) {
        this.zone = properties.zone();
    }

    public Route analyze(TravelPlan plan, List<Location> points) {
        List<Route.Stop> stops = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        double distance = 0;
        BigDecimal spent = BigDecimal.ZERO;
        Location lastWithCoordinates = null;
        Location lastWithTime = null;

        for (Location point : points) {
            Double leg = null;
            if (point.hasCoordinates()) {
                if (lastWithCoordinates != null) {
                    leg = distanceKm(lastWithCoordinates, point);
                    distance += leg;
                }
                lastWithCoordinates = point;
            } else {
                warnings.add("«%s»: немає координат, тому точку не враховано у відстані".formatted(point.getName()));
            }

            if (point.getBudget() != null) {
                spent = spent.add(point.getBudget());
            }

            LocalDateTime arrival = local(point.getArrival());
            LocalDateTime departure = local(point.getDeparture());
            if (outside(plan, arrival) || outside(plan, departure)) {
                warnings.add("«%s»: дати виходять за межі подорожі".formatted(point.getName()));
            }
            Instant start = point.getArrival() != null ? point.getArrival() : point.getDeparture();
            if (start != null) {
                if (lastWithTime != null && start.isBefore(end(lastWithTime))) {
                    warnings.add("«%s»: час перетинається з попередньою точкою «%s»"
                            .formatted(point.getName(), lastWithTime.getName()));
                }
                lastWithTime = point;
            }
            stops.add(new Route.Stop(point, arrival, departure, leg));
        }

        BigDecimal remaining = plan.getBudget() == null ? null : plan.getBudget().subtract(spent);
        if (remaining != null && remaining.signum() < 0) {
            warnings.add(0, "Витрати перевищують бюджет на %s %s"
                    .formatted(remaining.negate().toPlainString().replace('.', ','), plan.getCurrency()));
        }
        return new Route(List.copyOf(stops), distance, spent, remaining, List.copyOf(warnings));
    }

    /** Відстань по дузі великого кола (формула гаверсинусів). */
    static double distanceKm(Location a, Location b) {
        double lat1 = Math.toRadians(a.getLatitude().doubleValue());
        double lat2 = Math.toRadians(b.getLatitude().doubleValue());
        double dLat = lat2 - lat1;
        double dLng = Math.toRadians(b.getLongitude().doubleValue() - a.getLongitude().doubleValue());
        double h = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(lat1) * Math.cos(lat2) * Math.pow(Math.sin(dLng / 2), 2);
        return 2 * EARTH_RADIUS_KM * Math.asin(Math.min(1, Math.sqrt(h)));
    }

    private static Instant end(Location point) {
        return point.getDeparture() != null ? point.getDeparture() : point.getArrival();
    }

    private LocalDateTime local(Instant time) {
        return time == null ? null : LocalDateTime.ofInstant(time, zone);
    }

    private static boolean outside(TravelPlan plan, LocalDateTime time) {
        if (time == null) {
            return false;
        }
        LocalDate day = time.toLocalDate();
        return plan.getStartDate() != null && day.isBefore(plan.getStartDate())
                || plan.getEndDate() != null && day.isAfter(plan.getEndDate());
    }
}
