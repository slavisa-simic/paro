package rs.paro.catalog.infrastructure.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "price_list_checks")
class PriceListCheck {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String formatName;
    private LocalDate checkedOn;
    private LocalDate priceDate;
    private String outcome;
    private String errorMessage;

    protected PriceListCheck() {
    }

    PriceListCheck(String formatName, LocalDate checkedOn, LocalDate priceDate, String errorMessage) {
        this.formatName = formatName;
        this.checkedOn = checkedOn;
        this.priceDate = priceDate;
        this.errorMessage = errorMessage;
        if (priceDate == null) {
            outcome = "FAILED";
        } else {
            outcome = priceDate.isBefore(checkedOn) ? "STALE" : "CURRENT";
        }
    }

    Long id() {
        return id;
    }

    LocalDate checkedOn() {
        return checkedOn;
    }

    boolean failed() {
        return priceDate == null;
    }
}
