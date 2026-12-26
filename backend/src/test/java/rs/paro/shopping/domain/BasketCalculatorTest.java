package rs.paro.shopping.domain;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BasketCalculatorTest {

    private static final String BISCUITS = "8600043032574";
    private static final String COFFEE = "8606018311750";
    private static final String MILK = "8601500122135";

    private static final List<BasketItem> BASKET = List.of(
            new BasketItem(BISCUITS, 1),
            new BasketItem(COFFEE, 1),
            new BasketItem(MILK, 1)
    );

    // Cene pakovanja iz demo/cene.csv za 31.12.2026.
    private static final MarketPrices MAXI = new MarketPrices("Maxi", Map.of(
            BISCUITS, new BigDecimal("319.99"),
            COFFEE, new BigDecimal("429.99"),
            MILK, new BigDecimal("209.99")
    ));
    private static final MarketPrices GOMEX = new MarketPrices("Gomex doo", Map.of(
            BISCUITS, new BigDecimal("316.99"),
            COFFEE, new BigDecimal("549.99"),
            MILK, new BigDecimal("209.99")
    ));
    private static final MarketPrices UNIVEREXPORT_L = new MarketPrices("UNIVEREXPORT - L", Map.of(
            BISCUITS, new BigDecimal("327.99"),
            COFFEE, new BigDecimal("553.35"),
            MILK, new BigDecimal("147.99")
    ));

    private final BasketCalculator calculator = new BasketCalculator();

    @Test
    void matchesDemoTotalsAndChoosesMaxi() {
        BasketComparison comparison = calculator.compare(BASKET, List.of(MAXI, GOMEX, UNIVEREXPORT_L));

        MarketResult maxi = completeResult("Maxi", "959.97");
        MarketResult gomex = completeResult("Gomex doo", "1076.97");
        MarketResult univerexport = completeResult("UNIVEREXPORT - L", "1029.33");
        assertEquals(List.of(maxi, gomex, univerexport), comparison.results());
        assertEquals(Optional.of(maxi), comparison.cheapestMarket());
    }

    @Test
    void secondCoffeeAddsOnePackagePrice() {
        List<BasketItem> twoCoffees = List.of(
                new BasketItem(BISCUITS, 1),
                new BasketItem(COFFEE, 2),
                new BasketItem(MILK, 1)
        );

        BasketComparison comparison = calculator.compare(twoCoffees, List.of(MAXI));

        BigDecimal total = comparison.results().getFirst().total().orElseThrow();
        assertEquals(new BigDecimal("1389.96"), total);
        assertEquals(new BigDecimal("429.99"), total.subtract(new BigDecimal("959.97")));
    }

    @Test
    void marketWithoutMilkHasNoTotalAndCannotWin() {
        Map<String, BigDecimal> prices = new HashMap<>(MAXI.pricesByBarcode());
        prices.remove(MILK);
        MarketPrices maxiWithoutMilk = new MarketPrices("Maxi", prices);

        BasketComparison comparison = calculator.compare(BASKET, List.of(maxiWithoutMilk, GOMEX, UNIVEREXPORT_L));

        MarketResult maxi = comparison.results().getFirst();
        assertEquals(List.of(MILK), maxi.missingBarcodes());
        assertTrue(maxi.total().isEmpty());
        assertEquals(completeResult("UNIVEREXPORT - L", "1029.33"), comparison.cheapestMarket().orElseThrow());
    }

    @Test
    void listsAllMissingBarcodesAndHasNoWinnerWhenEveryMarketIsIncomplete() {
        MarketPrices onlyCoffee = new MarketPrices("A", Map.of(COFFEE, new BigDecimal("429.99")));
        MarketPrices onlyMilk = new MarketPrices("B", Map.of(MILK, new BigDecimal("209.99")));

        BasketComparison comparison = calculator.compare(BASKET, List.of(onlyCoffee, onlyMilk));

        assertEquals(List.of(
                new MarketResult("A", Optional.empty(), List.of(BISCUITS, MILK)),
                new MarketResult("B", Optional.empty(), List.of(BISCUITS, COFFEE))
        ), comparison.results());
        assertTrue(comparison.cheapestMarket().isEmpty());
    }

    @Test
    void equalTotalsKeepInputOrderEvenWithDifferentDecimalScales() {
        MarketPrices first = new MarketPrices("Market S", Map.of(COFFEE, new BigDecimal("100.00")));
        MarketPrices second = new MarketPrices("Market L", Map.of(COFFEE, new BigDecimal("100.0")));
        List<BasketItem> items = List.of(new BasketItem(COFFEE, 1));

        BasketComparison comparison = calculator.compare(items, List.of(first, second));

        assertEquals(List.of(completeResult("Market S", "100.00"), completeResult("Market L", "100.0")),
                comparison.results());
        assertEquals("Market S", comparison.cheapestMarket().orElseThrow().market());
        BasketComparison reversed = calculator.compare(items, List.of(second, first));
        assertEquals("Market L", reversed.cheapestMarket().orElseThrow().market());
    }

    @Test
    void emptyBasketHasNoWinner() {
        BasketComparison comparison = calculator.compare(List.of(), List.of(MAXI, GOMEX));

        assertTrue(comparison.results().isEmpty());
        assertTrue(comparison.cheapestMarket().isEmpty());
    }

    @Test
    void noMarketsMeansNoWinner() {
        BasketComparison comparison = calculator.compare(BASKET, List.of());

        assertTrue(comparison.results().isEmpty());
        assertTrue(comparison.cheapestMarket().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsNonPositiveQuantity(int quantity) {
        assertThrows(IllegalArgumentException.class, () -> new BasketItem(COFFEE, quantity));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rejectsMissingBarcode(String barcode) {
        assertThrows(IllegalArgumentException.class, () -> new BasketItem(barcode, 1));
    }

    @Test
    void leadingZerosArePartOfTheBarcode() {
        BasketItem item = new BasketItem("0000040338637", 1);
        MarketPrices market = new MarketPrices("A", Map.of(
                "0000040338637", new BigDecimal("12.00"),
                "40338637", new BigDecimal("99.00")
        ));

        BasketComparison comparison = calculator.compare(List.of(item), List.of(market));

        assertEquals(completeResult("A", "12.00"), comparison.cheapestMarket().orElseThrow());
    }

    @Test
    void addsDecimalPricesExactly() {
        List<BasketItem> items = List.of(new BasketItem("1", 1), new BasketItem("2", 1));
        MarketPrices market = new MarketPrices("A", Map.of(
                "1", new BigDecimal("0.10"),
                "2", new BigDecimal("0.20")
        ));

        BasketComparison comparison = calculator.compare(items, List.of(market));

        assertEquals(completeResult("A", "0.30"), comparison.cheapestMarket().orElseThrow());
    }

    private static MarketResult completeResult(String market, String total) {
        return new MarketResult(market, Optional.of(new BigDecimal(total)), List.of());
    }
}
