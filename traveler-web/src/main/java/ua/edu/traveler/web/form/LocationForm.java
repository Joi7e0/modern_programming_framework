package ua.edu.traveler.web.form;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;
import ua.edu.traveler.service.LocationData;
import ua.edu.traveler.service.LocationService.EditableLocation;

public class LocationForm {

    @NotBlank(message = "Вкажіть назву")
    @Size(max = 200, message = "Назва - до 200 символів")
    private String name;

    @Size(max = 500, message = "Адреса - до 500 символів")
    private String address;

    @DecimalMin(value = "-90", message = "Широта - від -90 до 90")
    @DecimalMax(value = "90", message = "Широта - від -90 до 90")
    @Digits(integer = 2, fraction = 6, message = "До 6 знаків після крапки")
    private BigDecimal latitude;

    @DecimalMin(value = "-180", message = "Довгота - від -180 до 180")
    @DecimalMax(value = "180", message = "Довгота - від -180 до 180")
    @Digits(integer = 3, fraction = 6, message = "До 6 знаків після крапки")
    private BigDecimal longitude;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime arrival;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime departure;

    @PositiveOrZero(message = "Бюджет не може бути від'ємним")
    @Digits(integer = 8, fraction = 2, message = "До 8 цифр і 2 знаки після крапки")
    private BigDecimal budget;

    @Size(max = 2000, message = "Нотатки - до 2000 символів")
    private String notes;

    private int version;

    public static LocationForm of(EditableLocation location) {
        LocationData data = location.data();
        LocationForm form = new LocationForm();
        form.name = data.name();
        form.address = data.address();
        form.latitude = data.latitude();
        form.longitude = data.longitude();
        form.arrival = data.arrival();
        form.departure = data.departure();
        form.budget = data.budget();
        form.notes = data.notes();
        form.version = location.version();
        return form;
    }

    public LocationData toData() {
        return new LocationData(name, address, latitude, longitude, arrival, departure, budget, notes);
    }

    @AssertTrue(message = "Відбуття не може бути раніше прибуття")
    public boolean isTimesOrdered() {
        return arrival == null || departure == null || !departure.isBefore(arrival);
    }

    @AssertTrue(message = "Вкажіть обидві координати або жодної")
    public boolean isCoordinatesComplete() {
        return (latitude == null) == (longitude == null);
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
    public LocalDateTime getArrival() { return arrival; }
    public void setArrival(LocalDateTime arrival) { this.arrival = arrival; }
    public LocalDateTime getDeparture() { return departure; }
    public void setDeparture(LocalDateTime departure) { this.departure = departure; }
    public BigDecimal getBudget() { return budget; }
    public void setBudget(BigDecimal budget) { this.budget = budget; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public int getVersion() { return version; }
    public void setVersion(int version) { this.version = version; }
}
