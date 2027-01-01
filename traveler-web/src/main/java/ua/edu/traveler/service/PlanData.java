package ua.edu.traveler.service;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Перевірені поля плану з форми. */
public record PlanData(String title, String description, LocalDate startDate, LocalDate endDate,
                       BigDecimal budget, String currency, boolean publicPlan) {
}
