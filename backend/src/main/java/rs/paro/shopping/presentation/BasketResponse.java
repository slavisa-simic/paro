package rs.paro.shopping.presentation;

import rs.paro.shopping.domain.BasketComparison;
import rs.paro.shopping.domain.MarketResult;
import rs.paro.shopping.domain.ShoppingPlan;

import java.math.BigDecimal;
import java.util.List;

public record BasketResponse(List<MarketTotal> results, String cheapestMarket, Plan bestPlan) {

    public record MarketTotal(String market, BigDecimal total, List<String> missingBarcodes) {
    }

    public record Plan(BigDecimal total, BigDecimal savings, List<Purchase> purchases) {
    }

    public record Purchase(String market, BigDecimal subtotal, List<Item> items) {
        static Purchase from(ShoppingPlan.Purchase purchase) {
            List<Item> items = purchase.items().stream().map(Item::from).toList();
            return new Purchase(purchase.market(), purchase.subtotal(), items);
        }
    }

    public record Item(String barcode, int quantity, BigDecimal packagePrice, BigDecimal total) {
        static Item from(ShoppingPlan.PricedItem price) {
            return new Item(price.item().barcode(), price.item().quantity(), price.packagePrice(), price.total());
        }
    }

    static BasketResponse from(BasketComparison comparison) {
        List<MarketTotal> results = comparison.results().stream()
                .map(result -> new MarketTotal(
                        result.market(), result.total().orElse(null), result.missingBarcodes()))
                .toList();
        String cheapestMarket = comparison.cheapestMarket().map(MarketResult::market).orElse(null);
        Plan bestPlan = comparison.bestPlan()
                .map(plan -> new Plan(plan.total(), comparison.savings().orElse(null),
                        plan.purchases().stream().map(Purchase::from).toList()))
                .orElse(null);
        return new BasketResponse(results, cheapestMarket, bestPlan);
    }
}
