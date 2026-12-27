package rs.paro.catalog.infrastructure.persistence;

import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.time.LocalDate;

@Embeddable
record DailyPriceId(String barcode, String formatName, LocalDate priceDate) implements Serializable {
}
