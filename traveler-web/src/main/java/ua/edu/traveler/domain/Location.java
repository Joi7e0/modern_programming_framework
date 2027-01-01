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
import java.time.Instant;
import java.util.UUID;

/** Точка маршруту. */
@Entity
@Table(name = "locations")
public class Location {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "travel_plan_id", nullable = false, updatable = false)
    private TravelPlan plan;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "text")
    private String address;

    @Column(precision = 10, scale = 6)
    private BigDecimal latitude;

    @Column(precision = 11, scale = 6)
    private BigDecimal longitude;

    @Column(name = "visit_order", nullable = false)
    private int visitOrder;

    @Column(name = "arrival_date")
    private Instant arrival;

    @Column(name = "departure_date")
    private Instant departure;

    @Column(precision = 10, scale = 2)
    private BigDecimal budget;

    @Column(columnDefinition = "text")
    private String notes;

    @Version
    @Column(nullable = false)
    private int version = 1;

    protected Location() {
    }

    public Location(TravelPlan plan, int visitOrder) {
        this.plan = plan;
        this.visitOrder = visitOrder;
    }

    public boolean hasCoordinates() {
        return latitude != null && longitude != null;
    }

    public UUID getId() { return id; }
    public TravelPlan getPlan() { return plan; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
    public int getVisitOrder() { return visitOrder; }
    public Instant getArrival() { return arrival; }
    public void setArrival(Instant arrival) { this.arrival = arrival; }
    public Instant getDeparture() { return departure; }
    public void setDeparture(Instant departure) { this.departure = departure; }
    public BigDecimal getBudget() { return budget; }
    public void setBudget(BigDecimal budget) { this.budget = budget; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public int getVersion() { return version; }
}
