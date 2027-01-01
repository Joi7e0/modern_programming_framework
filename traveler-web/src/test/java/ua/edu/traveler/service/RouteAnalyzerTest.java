package ua.edu.traveler.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.Test;
import ua.edu.traveler.config.TravelerProperties;
import ua.edu.traveler.domain.AppUser;
import ua.edu.traveler.domain.Location;
import ua.edu.traveler.domain.TravelPlan;

class RouteAnalyzerTest {

    private static final ZoneId ZONE = ZoneId.of("Europe/Kyiv");

    private final RouteAnalyzer analyzer = new RouteAnalyzer(new TravelerProperties(ZONE, 6));
    private final TravelPlan plan = new TravelPlan(new AppUser("olena", "hash"));

    @Test
    void countsDistanceBetweenKyivAndLviv() {
        Route route = analyzer.analyze(plan, List.of(
                point("Київ", "50.4501", "30.5234"), point("Львів", "49.8397", "24.0297")));

        assertThat(route.distanceKm()).isCloseTo(469, within(3.0));
        assertThat(route.stops().getFirst().legKm()).isNull();
        assertThat(route.warnings()).isEmpty();
    }

    @Test
    void skipsPointWithoutCoordinatesAndWarns() {
        Route route = analyzer.analyze(plan, List.of(
                point("Київ", "50.4501", "30.5234"), point("Десь", null, null), point("Львів", "49.8397", "24.0297")));

        assertThat(route.distanceKm()).isCloseTo(469, within(3.0));
        assertThat(route.warnings()).singleElement().asString().contains("Десь", "немає координат");
    }

    @Test
    void warnsWhenBudgetExceeded() {
        plan.setBudget(new BigDecimal("100.00"));
        plan.setCurrency("EUR");
        Location hotel = point("Готель", "50", "30");
        hotel.setBudget(new BigDecimal("130.50"));

        Route route = analyzer.analyze(plan, List.of(hotel));

        assertThat(route.remaining()).isEqualByComparingTo("-30.50");
        assertThat(route.warnings()).containsExactly("Витрати перевищують бюджет на 30,50 EUR");
    }

    @Test
    void warnsAboutOverlapAndDatesOutsidePlan() {
        plan.setStartDate(LocalDate.of(2027, 5, 1));
        plan.setEndDate(LocalDate.of(2027, 5, 2));
        Location first = point("Перша", "50", "30");
        time(first, "2027-05-01T10:00", "2027-05-01T15:00");
        Location second = point("Друга", "50", "30");
        time(second, "2027-05-01T14:00", "2027-05-03T09:00");

        assertThat(analyzer.analyze(plan, List.of(first, second)).warnings())
                .hasSize(2)
                .anyMatch(w -> w.contains("Друга") && w.contains("за межі"))
                .anyMatch(w -> w.contains("Друга") && w.contains("перетинається"));
    }

    private Location point(String name, String lat, String lng) {
        Location location = new Location(plan, 1);
        location.setName(name);
        location.setLatitude(lat == null ? null : new BigDecimal(lat));
        location.setLongitude(lng == null ? null : new BigDecimal(lng));
        return location;
    }

    private static void time(Location location, String arrival, String departure) {
        location.setArrival(LocalDateTime.parse(arrival).atZone(ZONE).toInstant());
        location.setDeparture(LocalDateTime.parse(departure).atZone(ZONE).toInstant());
    }
}
