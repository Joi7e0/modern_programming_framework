package ua.edu.traveler.web.form;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import ua.edu.traveler.service.PlanFilter;

public class SearchForm {

    @Size(max = 100, message = "До 100 символів")
    private String text;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate from;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate to;

    private String currency;

    @PositiveOrZero(message = "Бюджет не може бути від'ємним")
    private BigDecimal maxBudget;

    private PlanFilter.Order order = PlanFilter.Order.NEWEST;

    public PlanFilter toFilter() {
        return new PlanFilter(text, from, to, currency, maxBudget, order == null ? PlanFilter.Order.NEWEST : order);
    }

    // суми в різних валютах порівнювати не можна
    @AssertTrue(message = "Щоб шукати за бюджетом, виберіть валюту")
    public boolean isBudgetComparable() {
        return maxBudget == null || currency != null;
    }

    @AssertTrue(message = "Кінець періоду не може бути раніше початку")
    public boolean isPeriodOrdered() {
        return from == null || to == null || !to.isBefore(from);
    }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public LocalDate getFrom() { return from; }
    public void setFrom(LocalDate from) { this.from = from; }
    public LocalDate getTo() { return to; }
    public void setTo(LocalDate to) { this.to = to; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public BigDecimal getMaxBudget() { return maxBudget; }
    public void setMaxBudget(BigDecimal maxBudget) { this.maxBudget = maxBudget; }
    public PlanFilter.Order getOrder() { return order; }
    public void setOrder(PlanFilter.Order order) { this.order = order; }
}
