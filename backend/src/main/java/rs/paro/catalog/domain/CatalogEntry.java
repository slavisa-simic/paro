package rs.paro.catalog.domain;

import java.time.LocalDate;
import java.util.Objects;

public record CatalogEntry(
        String barcode,
        String productName,
        String brand,
        String category,
        String formatName,
        LocalDate priceDate,
        PackagePrice price
) {
    public CatalogEntry {
        if (barcode == null || !barcode.matches("[0-9]{13}")) {
            throw new IllegalArgumentException("Barkod mora da sadrži 13 cifara.");
        }
        if (productName == null || productName.isBlank()) {
            throw new IllegalArgumentException("Nedostaje naziv proizvoda.");
        }
        if (formatName == null || formatName.isBlank()) {
            throw new IllegalArgumentException("Nedostaje format cenovnika.");
        }
        Objects.requireNonNull(priceDate, "Nedostaje datum cenovnika.");
        Objects.requireNonNull(price, "Nedostaje cena pakovanja.");
    }
}
