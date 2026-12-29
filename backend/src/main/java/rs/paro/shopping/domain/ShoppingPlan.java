package rs.paro.shopping.domain;

import java.math.BigDecimal;
import java.util.List;

public record ShoppingPlan(List<Purchase> purchases) {

    public ShoppingPlan {
        purchases = List.copyOf(purchases);
    }

    public BigDecimal total() {
        return purchases.stream().map(Purchase::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public record Purchase(String market, List<PricedItem> items) {
        public Purchase {
            items = List.copyOf(items);
        }

        public BigDecimal subtotal() {
            return items.stream().map(PricedItem::total).reduce(BigDecimal.ZERO, BigDecimal::add);
        }
    }

    public record PricedItem(BasketItem item, BigDecimal packagePrice) {
        public BigDecimal total() {
            return packagePrice.multiply(BigDecimal.valueOf(item.quantity()));
        }
    }
}
