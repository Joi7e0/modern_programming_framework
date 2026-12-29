package ua.edu.traveler.web.form;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import ua.edu.traveler.domain.TravelPlan;
import ua.edu.traveler.service.PlanData;

public class PlanForm {

    @NotBlank(message = "Вкажіть назву")
    @Size(max = 200, message = "Назва - до 200 символів")
    private String title;

    @Size(max = 5000, message = "Опис - до 5000 символів")
    private String description;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    @PositiveOrZero(message = "Бюджет не може бути від'ємним")
    @Digits(integer = 8, fraction = 2, message = "До 8 цифр і 2 знаки після крапки")
    private BigDecimal budget;

    @NotNull(message = "Виберіть валюту")
    @Pattern(regexp = "[A-Z]{3}", message = "Код валюти - три великі латинські літери")
    private String currency = "UAH";

    private boolean publicPlan;

    /** Версія, з якою відкрили форму; для нового плану не використовується. */
    private int version;

    public static PlanForm of(TravelPlan plan) {
        PlanForm form = new PlanForm();
        form.title = plan.getTitle();
        form.description = plan.getDescription();
        form.startDate = plan.getStartDate();
        form.endDate = plan.getEndDate();
        form.budget = plan.getBudget();
        form.currency = plan.getCurrency();
        form.publicPlan = plan.isPublicPlan();
        form.version = plan.getVersion();
        return form;
    }

    public PlanData toData() {
        return new PlanData(title, description, startDate, endDate, budget, currency, publicPlan);
    }

    @AssertTrue(message = "Кінець подорожі не може бути раніше початку")
    public boolean isDatesOrdered() {
        return startDate == null || endDate == null || !endDate.isBefore(startDate);
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public BigDecimal getBudget() { return budget; }
    public void setBudget(BigDecimal budget) { this.budget = budget; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public boolean isPublicPlan() { return publicPlan; }
    public void setPublicPlan(boolean publicPlan) { this.publicPlan = publicPlan; }
    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }
}
