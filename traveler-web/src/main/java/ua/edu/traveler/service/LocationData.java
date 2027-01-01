package ua.edu.traveler.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Перевірені поля точки маршруту з форми; час - місцевий (traveler.zone). */
public record LocationData(String name, String address, BigDecimal latitude, BigDecimal longitude,
                           LocalDateTime arrival, LocalDateTime departure, BigDecimal budget, String notes) {
}
