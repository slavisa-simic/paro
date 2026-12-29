package rs.paro.shopping.domain;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public record BasketComparison(List<MarketResult> results, Optional<MarketResult> cheapestMarket,
                               Optional<ShoppingPlan> bestPlan) {

    public BasketComparison {
        results = List.copyOf(results);
    }

    public Optional<BigDecimal> savings() {
        if (bestPlan.isEmpty()) {
            return Optional.empty();
        }
        BigDecimal total = bestPlan.get().total();
        return cheapestMarket.flatMap(MarketResult::total).map(single -> single.subtract(total));
    }
}
