package ua.edu.traveler.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.hibernate.annotations.Formula;

@Entity
@Table(name = "travel_plans")
public class TravelPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false, updatable = false)
    private AppUser owner;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(precision = 10, scale = 2)
    private BigDecimal budget;

    @Column(nullable = false, length = 3)
    private String currency = "UAH";

    @Column(name = "is_public", nullable = false)
    private boolean publicPlan;

    /** Приховано адміністратором: автор не може знову опублікувати план. */
    @Column(name = "hidden_by_admin", nullable = false)
    private boolean hiddenByAdmin;

    /** Оптимістичне блокування; у БД CHECK (version > 0), тому відлік з 1. */
    @Version
    @Column(nullable = false)
    private int version = 1;

    /** Заповнює тригер update_travel_plans_updated_at. */
    @Column(name = "updated_at", insertable = false, updatable = false)
    private OffsetDateTime updatedAt;

    @Formula("(select count(*) from locations l where l.travel_plan_id = id)")
    private int locationCount;

    protected TravelPlan() {
    }

    public TravelPlan(AppUser owner) {
        this.owner = owner;
    }

    public UUID getId() { return id; }
    public AppUser getOwner() { return owner; }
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
    public boolean isHiddenByAdmin() { return hiddenByAdmin; }
    public void setHiddenByAdmin(boolean hiddenByAdmin) { this.hiddenByAdmin = hiddenByAdmin; }
    public int getVersion() { return version; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public int getLocationCount() { return locationCount; }
}
