package rs.paro.shopping.presentation;

import rs.paro.shopping.domain.BasketComparison;
import rs.paro.shopping.domain.MarketResult;

import java.math.BigDecimal;
import java.util.List;

public record BasketResponse(List<MarketTotal> results, String cheapestMarket) {

    public record MarketTotal(String market, BigDecimal total, List<String> missingBarcodes) {
    }

    static BasketResponse from(BasketComparison comparison) {
        List<MarketTotal> results = comparison.results().stream()
                .map(result -> new MarketTotal(
                        result.market(), result.total().orElse(null), result.missingBarcodes()))
                .toList();
        String cheapestMarket = comparison.cheapestMarket().map(MarketResult::market).orElse(null);
        return new BasketResponse(results, cheapestMarket);
    }
}
