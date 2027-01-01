package ua.edu.traveler.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import ua.edu.traveler.domain.Location;

/**
 * Маршрут плану з підрахунками.
 *
 * @param distanceKm довжина маршруту по прямих між сусідніми точками з координатами
 * @param spent      сума бюджетів точок
 * @param remaining  скільки лишилося від бюджету плану; null, якщо бюджет плану не задано
 */
public record Route(List<Stop> stops, double distanceKm, BigDecimal spent, BigDecimal remaining, List<String> warnings) {

    /** @param legKm відстань від попередньої точки з координатами; null, якщо порахувати не можна */
    public record Stop(Location location, LocalDateTime arrival, LocalDateTime departure, Double legKm) {
    }
}
