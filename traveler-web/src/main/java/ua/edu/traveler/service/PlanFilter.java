package ua.edu.traveler.service;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Умови пошуку в каталозі; null - умову не задано. */
public record PlanFilter(String text, LocalDate from, LocalDate to, String currency, BigDecimal maxBudget, Order order) {

    public enum Order {
        NEWEST, START_DATE, TITLE
    }
}
