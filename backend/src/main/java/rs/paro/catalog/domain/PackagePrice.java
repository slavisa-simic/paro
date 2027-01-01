package rs.paro.catalog.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PackagePrice(BigDecimal regular, BigDecimal discount, LocalDate startsOn, LocalDate endsOn) {

    public PackagePrice {
        if (regular == null) {
            throw new IllegalArgumentException("Nedostaje redovna cena.");
        }
        if (regular.signum() <= 0) {
            throw new IllegalArgumentException("Redovna cena mora biti pozitivna.");
        }
        checkPrecision(regular);

        if (discount == null || discount.signum() == 0) {
            discount = null;
        } else {
            checkPrecision(discount);
            if (discount.signum() < 0 || discount.compareTo(regular) >= 0) {
                throw new IllegalArgumentException("Snižena cena mora biti pozitivna i manja od redovne.");
            }
            if (startsOn == null || endsOn == null || startsOn.isAfter(endsOn)) {
                throw new IllegalArgumentException("Neispravan period sniženja.");
            }
        }
    }

    public BigDecimal on(LocalDate priceDate) {
        if (discount != null && !priceDate.isBefore(startsOn) && !priceDate.isAfter(endsOn)) {
            return discount;
        }
        return regular;
    }

    private static void checkPrecision(BigDecimal amount) {
        BigDecimal value = amount.stripTrailingZeros();
        if (value.scale() > 2 || value.precision() - value.scale() > 10) {
            throw new IllegalArgumentException("Cena ne može da se zapiše bez gubitka preciznosti.");
        }
    }
}
