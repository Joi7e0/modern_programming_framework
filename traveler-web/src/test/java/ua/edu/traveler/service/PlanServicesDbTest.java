package ua.edu.traveler.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.IntStream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import ua.edu.traveler.domain.Location;
import ua.edu.traveler.domain.TravelPlan;
import ua.edu.traveler.repository.AppUserRepository;
import ua.edu.traveler.repository.TravelPlanRepository;
import ua.edu.traveler.service.error.BusinessRuleException;
import ua.edu.traveler.service.error.ConcurrentEditException;
import ua.edu.traveler.service.error.ForbiddenOperationException;
import ua.edu.traveler.service.error.NotFoundException;

/** Сервіси разом зі справжнім PostgreSQL: пошук, права, версії, порядок точок. */
@SpringBootTest
@ActiveProfiles("test")
class PlanServicesDbTest {

    @Autowired PlanService plans;
    @Autowired LocationService locations;
    @Autowired AppUserRepository users;
    @Autowired TravelPlanRepository planRepository;

    private Viewer olena;
    private Viewer other;
    private final List<UUID> created = new ArrayList<>();

    @BeforeEach
    void findUsers() {
        olena = new Viewer(users.findByUsernameIgnoreCase("olena").orElseThrow().getId(), false);
        other = new Viewer(users.findByUsernameIgnoreCase("mandriv").orElseThrow().getId(), false);
    }

    @AfterEach
    void removeCreated() {
        planRepository.deleteAllById(created);
    }

    @Test
    void searchIgnoresCaseOfUkrainianLettersAndLooksIntoLocations() {
        assertThat(titles(filter("ГОВЕРЛА", null, null))).containsExactly("Карпати: Яремче і Говерла");
        assertThat(titles(filter("прага", null, null))).containsExactly("Столиці Центральної Європи");
    }

    @Test
    void searchTreatsPercentAsText() {
        assertThat(titles(filter("%", null, null))).isEmpty();
    }

    @Test
    void searchFiltersByBudgetAndNeverShowsPrivatePlans() {
        assertThat(titles(filter(null, "UAH", new BigDecimal("9000"))))
                .containsExactlyInAnyOrder("Вихідні у Львові", "Замки Тернопільщини");
        assertThat(titles(filter("Одесі", null, null))).isEmpty();
    }

    @Test
    void searchFindsTripsThatOverlapPeriod() {
        PlanFilter may = new PlanFilter(null, LocalDate.of(2027, 5, 15), LocalDate.of(2027, 5, 31), null, null,
                PlanFilter.Order.TITLE);
        assertThat(titles(may)).containsExactly("Столиці Центральної Європи");
    }

    @Test
    void privatePlanIsInvisibleAndPublicIsReadOnlyForOthers() {
        UUID secret = create("Приватний", false);
        UUID open = create("Відкритий", true);

        assertThatThrownBy(() -> plans.details(secret, other)).isInstanceOf(NotFoundException.class);
        assertThatThrownBy(() -> plans.details(secret, Viewer.GUEST)).isInstanceOf(NotFoundException.class);
        assertThat(plans.details(open, other).editable()).isFalse();
        assertThatThrownBy(() -> plans.delete(open, other)).isInstanceOf(ForbiddenOperationException.class);
        assertThatThrownBy(() -> locations.add(open, point("X"), other)).isInstanceOf(ForbiddenOperationException.class);
        assertThat(plans.details(secret, new Viewer(other.id(), true)).editable()).isTrue();
    }

    @Test
    void staleFormIsRejected() {
        UUID id = create("Перша назва", false);
        int version = plans.forEdit(id, olena).getVersion();
        assertThat(version).isEqualTo(1);

        plans.update(id, version, data("Друга назва", false), olena);

        assertThatThrownBy(() -> plans.update(id, version, data("Застаріла", false), olena))
                .isInstanceOf(ConcurrentEditException.class);
        assertThat(plans.forEdit(id, olena).getTitle()).isEqualTo("Друга назва");
    }

    @Test
    void movingAndDeletingKeepsOrderWithoutGaps() {
        UUID id = create("Порядок", false);
        List.of("A", "B", "C").forEach(name -> locations.add(id, point(name), olena));

        locations.move(id, idOf(id, "C"), LocationService.Direction.UP, olena);
        assertThat(route(id)).containsExactly("1A", "2C", "3B");

        locations.move(id, idOf(id, "A"), LocationService.Direction.UP, olena);
        locations.delete(id, idOf(id, "A"), olena);
        assertThat(route(id)).containsExactly("1C", "2B");
    }

    @Test
    void parallelAddsGetDifferentNumbers() throws Exception {
        UUID id = create("Паралельно", false);
        try (var pool = Executors.newFixedThreadPool(8)) {
            List<Future<?>> tasks = new ArrayList<>();
            for (int i = 0; i < 20; i++) {
                String name = "P" + i;
                tasks.add(pool.submit(() -> locations.add(id, point(name), olena)));
            }
            for (Future<?> task : tasks) {
                task.get();
            }
        }
        assertThat(plans.details(id, olena).route().stops()).extracting(s -> s.location().getVisitOrder())
                .containsExactlyElementsOf(IntStream.rangeClosed(1, 20).boxed().toList());
    }

    @Test
    void copyIsPrivateAndShiftsAllDates() {
        UUID source = create("Оригінал", true);
        locations.add(source, point("Точка"), olena);

        UUID copy = plans.copy(source, LocalDate.of(2027, 8, 11), other);
        created.add(copy);

        PlanService.PlanDetails details = plans.details(copy, other);
        assertThat(details.plan().isPublicPlan()).isFalse();
        assertThat(details.plan().getEndDate()).isEqualTo(LocalDate.of(2027, 8, 13));
        // 10:00 лишається 10:00, хоча між датами перехід на літній час
        assertThat(details.route().stops().getFirst().arrival()).isEqualTo(LocalDateTime.of(2027, 8, 11, 10, 0));
        assertThatThrownBy(() -> plans.details(copy, olena)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void editingPointWhileItIsMovedLosesNothing() throws Exception {
        UUID id = create("Правка і переміщення", false);
        List.of("A", "B", "C").forEach(name -> locations.add(id, point(name), olena));
        try (var pool = Executors.newFixedThreadPool(2)) {
            for (int i = 0; i < 40; i++) {
                String name = "A" + i;
                Location first = plans.details(id, olena).route().stops().getFirst().location();
                Future<?> edit = pool.submit(() -> locations.update(id, first.getId(), first.getVersion(), point(name), olena));
                Future<?> move = pool.submit(() -> locations.move(id, first.getId(), LocationService.Direction.DOWN, olena));
                edit.get();
                move.get();

                Location second = plans.details(id, olena).route().stops().get(1).location();
                assertThat(second.getId()).isEqualTo(first.getId());
                assertThat(second.getName()).isEqualTo(name);
            }
        }
    }

    @Test
    void authorCannotPublishPlanHiddenByAdmin() {
        UUID id = create("Недоречний", true);
        Viewer admin = new Viewer(other.id(), true);
        assertThatThrownBy(() -> plans.hideFromCatalog(id, olena)).isInstanceOf(ForbiddenOperationException.class);
        plans.hideFromCatalog(id, admin);

        assertThatThrownBy(() -> plans.update(id, version(id), data("Недоречний", true), olena))
                .isInstanceOf(BusinessRuleException.class);
        plans.update(id, version(id), data("Нова назва", false), olena);

        UUID copy = plans.copy(id, null, olena);
        created.add(copy);
        assertThatThrownBy(() -> plans.update(copy, version(copy), data("Копія", true), olena))
                .isInstanceOf(BusinessRuleException.class);

        plans.allowPublishing(id, admin);
        plans.update(id, version(id), data("Виправлений", true), olena);
        assertThat(titles(filter("Виправлений", null, null))).containsExactly("Виправлений");
    }

    @Test
    void copyOfPlanWithContradictoryDatesIsSaved() {
        PlanData noStart = new PlanData("Без початку", null, null, LocalDate.of(2027, 5, 10), null, "UAH", true);
        UUID source = plans.create(noStart, olena);
        created.add(source);
        LocalDateTime arrival = LocalDateTime.of(2027, 5, 20, 3, 50);
        locations.add(source, new LocationData("Точка", null, null, null, arrival, arrival.plusMinutes(20), null, null), olena);

        // 28.03.2027 о 03:00 годинник переводять на 04:00
        UUID copy = plans.copy(source, LocalDate.of(2027, 3, 28), other);
        created.add(copy);

        PlanService.PlanDetails details = plans.details(copy, other);
        assertThat(details.plan().getStartDate()).isEqualTo(LocalDate.of(2027, 3, 28));
        assertThat(details.plan().getEndDate()).isNull();
        assertThat(details.route().stops().getFirst().departure()).isEqualTo(LocalDateTime.of(2027, 3, 28, 4, 50));
    }

    @Test
    void hugePageNumberGivesEmptyPage() {
        assertThat(plans.searchPublic(filter(null, null, null), Integer.MAX_VALUE).getContent()).isEmpty();
    }

    private int version(UUID planId) {
        return plans.forEdit(planId, olena).getVersion();
    }

    private UUID create(String title, boolean isPublic) {
        UUID id = plans.create(data(title, isPublic), olena);
        created.add(id);
        return id;
    }

    private static PlanData data(String title, boolean isPublic) {
        return new PlanData(title, null, LocalDate.of(2027, 2, 1), LocalDate.of(2027, 2, 3), null, "USD", isPublic);
    }

    private static LocationData point(String name) {
        return new LocationData(name, null, null, null, LocalDateTime.of(2027, 2, 1, 10, 0), null, null, null);
    }

    private static PlanFilter filter(String text, String currency, BigDecimal max) {
        return new PlanFilter(text, null, null, currency, max, PlanFilter.Order.TITLE);
    }

    private List<String> titles(PlanFilter filter) {
        return plans.searchPublic(filter, 0).map(TravelPlan::getTitle).getContent();
    }

    private UUID idOf(UUID planId, String name) {
        return plans.details(planId, olena).route().stops().stream().map(Route.Stop::location)
                .filter(l -> l.getName().equals(name)).findFirst().orElseThrow().getId();
    }

    private List<String> route(UUID planId) {
        return plans.details(planId, olena).route().stops().stream()
                .map(s -> s.location().getVisitOrder() + s.location().getName()).toList();
    }
}
