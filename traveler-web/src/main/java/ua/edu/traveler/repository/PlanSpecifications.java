package ua.edu.traveler.repository;

import jakarta.persistence.criteria.Subquery;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;
import ua.edu.traveler.domain.Location;
import ua.edu.traveler.domain.TravelPlan;

/** Умови пошуку планів, з яких сервіс складає запит. */
public final class PlanSpecifications {

    private static final char ESCAPE = '\\';

    private PlanSpecifications() {
    }

    public static Specification<TravelPlan> isPublic() {
        return (plan, query, cb) -> cb.isTrue(plan.get("publicPlan"));
    }

    public static Specification<TravelPlan> ownedBy(UUID ownerId) {
        return (plan, query, cb) -> cb.equal(plan.get("owner").get("id"), ownerId);
    }

    /** Текст шукається в назві, описі та в назвах точок маршруту. */
    public static Specification<TravelPlan> containsText(String text) {
        String pattern = "%" + escapeLike(text.toLowerCase(Locale.ROOT)) + "%";
        return (plan, query, cb) -> {
            Subquery<Integer> points = query.subquery(Integer.class);
            var location = points.from(Location.class);
            points.select(cb.literal(1)).where(
                    cb.equal(location.get("plan"), plan),
                    cb.like(cb.lower(location.get("name")), pattern, ESCAPE));
            return cb.or(
                    cb.like(cb.lower(plan.get("title")), pattern, ESCAPE),
                    cb.like(cb.lower(plan.get("description")), pattern, ESCAPE),
                    cb.exists(points));
        };
    }

    /** Подорож закінчується не раніше from. */
    public static Specification<TravelPlan> endsOnOrAfter(LocalDate from) {
        return (plan, query, cb) -> cb.greaterThanOrEqualTo(
                cb.coalesce(plan.<LocalDate>get("endDate"), plan.<LocalDate>get("startDate")), from);
    }

    /** Подорож починається не пізніше to. */
    public static Specification<TravelPlan> startsOnOrBefore(LocalDate to) {
        return (plan, query, cb) -> cb.lessThanOrEqualTo(plan.get("startDate"), to);
    }

    public static Specification<TravelPlan> inCurrency(String currency) {
        return (plan, query, cb) -> cb.equal(plan.get("currency"), currency);
    }

    public static Specification<TravelPlan> budgetUpTo(BigDecimal max) {
        return (plan, query, cb) -> cb.lessThanOrEqualTo(plan.get("budget"), max);
    }

    /** Символи % і _ у запиті користувача - звичайний текст, а не шаблон LIKE. */
    static String escapeLike(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
