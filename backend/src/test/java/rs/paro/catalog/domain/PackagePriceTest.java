package rs.paro.catalog.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PackagePriceTest {

    private static final BigDecimal REGULAR = new BigDecimal("509.99");
    private static final BigDecimal DISCOUNT = new BigDecimal("429.99");
    private static final LocalDate START = LocalDate.of(2026, 12, 24);
    private static final LocalDate END = LocalDate.of(2027, 1, 6);

    @Test
    void discountIncludesBothBoundaryDates() {
        PackagePrice price = new PackagePrice(REGULAR, DISCOUNT, START, END);

        assertEquals(REGULAR, price.on(START.minusDays(1)));
        assertEquals(DISCOUNT, price.on(START));
        assertEquals(DISCOUNT, price.on(END));
        assertEquals(REGULAR, price.on(END.plusDays(1)));
    }

    @Test
    void emptyOrZeroDiscountUsesRegularPrice() {
        assertEquals(REGULAR, new PackagePrice(REGULAR, null, null, null).on(START));
        assertEquals(REGULAR, new PackagePrice(REGULAR, BigDecimal.ZERO, null, null).on(START));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "0.001", "10000000000.00"})
    void rejectsInvalidRegularPrices(String amount) {
        assertThrows(IllegalArgumentException.class,
                () -> new PackagePrice(new BigDecimal(amount), null, null, null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"-1", "509.99", "510.00"})
    void rejectsInvalidDiscounts(String amount) {
        assertThrows(IllegalArgumentException.class,
                () -> new PackagePrice(REGULAR, new BigDecimal(amount), START, END));
    }

    @Test
    void rejectsIncompleteOrReversedDiscountPeriods() {
        assertThrows(IllegalArgumentException.class, () -> new PackagePrice(REGULAR, DISCOUNT, START, null));
        assertThrows(IllegalArgumentException.class, () -> new PackagePrice(REGULAR, DISCOUNT, END, START));
    }
}
