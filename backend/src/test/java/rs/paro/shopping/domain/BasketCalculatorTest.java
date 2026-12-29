package rs.paro.shopping.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BasketCalculatorTest {

    private static final String BISCUITS = "8600043032574";
    private static final String COFFEE = "8606018311750";
    private static final String MILK = "8601500122135";

    private final BasketCalculator calculator = new BasketCalculator();
    private final MarketPrices maxi = new MarketPrices("Maxi", Map.of(
            BISCUITS, new BigDecimal("319.99"),
            COFFEE, new BigDecimal("429.99"),
            MILK, new BigDecimal("209.99")
    ));

    @Test
    void comparesOneAndTwoMarketsForTheDemoBasket() {
        MarketPrices gomex = new MarketPrices("Gomex doo", Map.of(
                BISCUITS, new BigDecimal("316.99"),
                COFFEE, new BigDecimal("549.99"),
                MILK, new BigDecimal("209.99")
        ));
        MarketPrices univerexport = new MarketPrices("UNIVEREXPORT - L", Map.of(
                BISCUITS, new BigDecimal("327.99"),
                COFFEE, new BigDecimal("553.35"),
                MILK, new BigDecimal("147.99")
        ));

        BasketComparison comparison = calculator.compare(basketWithCoffee(1), List.of(gomex, maxi, univerexport));

        assertEquals("Maxi", comparison.cheapestMarket().orElseThrow().market());
        assertEquals(new BigDecimal("1076.97"), comparison.results().get(0).total().orElseThrow());
        assertEquals(new BigDecimal("959.97"), comparison.results().get(1).total().orElseThrow());
        assertEquals(new BigDecimal("1029.33"), comparison.results().get(2).total().orElseThrow());

        ShoppingPlan plan = comparison.bestPlan().orElseThrow();
        assertEquals(new BigDecimal("897.97"), plan.total());
        assertEquals(new BigDecimal("62.00"), comparison.savings().orElseThrow());
        assertEquals("Maxi", plan.purchases().getFirst().market());
        assertEquals("UNIVEREXPORT - L", plan.purchases().getLast().market());
    }

    @Test
    void calculatesTotalWithTwoCoffees() {
        BasketComparison comparison = calculator.compare(basketWithCoffee(2), List.of(maxi));

        assertEquals(new BigDecimal("1389.96"), comparison.results().getFirst().total().orElseThrow());
    }

    private List<BasketItem> basketWithCoffee(int coffeeQuantity) {
        return List.of(
                new BasketItem(BISCUITS, 1),
                new BasketItem(COFFEE, coffeeQuantity),
                new BasketItem(MILK, 1)
        );
    }
}
