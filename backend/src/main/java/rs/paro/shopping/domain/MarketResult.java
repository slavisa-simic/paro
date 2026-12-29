package rs.paro.shopping.domain;

import rs.paro.shopping.domain.ShoppingPlan.Purchase;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public record MarketResult(Purchase purchase, List<String> missingBarcodes) {

    public MarketResult {
        missingBarcodes = List.copyOf(missingBarcodes);
    }

    public String market() {
        return purchase.market();
    }

    public Optional<BigDecimal> total() {
        return missingBarcodes.isEmpty() ? Optional.of(purchase.subtotal()) : Optional.empty();
    }
}
