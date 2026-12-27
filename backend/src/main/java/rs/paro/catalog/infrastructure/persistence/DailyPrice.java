package rs.paro.catalog.infrastructure.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import rs.paro.catalog.application.ProductPrice;
import rs.paro.catalog.domain.CatalogEntry;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "daily_prices")
class DailyPrice {

    @EmbeddedId
    private DailyPriceId id;

    @Column(precision = 12, scale = 2)
    private BigDecimal regularPrice;

    @Column(precision = 12, scale = 2)
    private BigDecimal packagePrice;

    private LocalDate downloadedOn;
    private String sourceFile;

    protected DailyPrice() {
    }

    DailyPrice(CatalogEntry entry, String sourceFile, LocalDate downloadedOn) {
        this.id = new DailyPriceId(entry.barcode(), entry.formatName(), entry.priceDate());
        this.regularPrice = entry.price().regular();
        this.packagePrice = entry.price().on(entry.priceDate());
        this.downloadedOn = downloadedOn;
        this.sourceFile = sourceFile;
    }

    String barcode() {
        return id.barcode();
    }

    String formatName() {
        return id.formatName();
    }

    BigDecimal packagePrice() {
        return packagePrice;
    }

    ProductPrice toProductPrice() {
        return new ProductPrice(id.formatName(), regularPrice, packagePrice, id.priceDate(), downloadedOn, sourceFile);
    }
}
