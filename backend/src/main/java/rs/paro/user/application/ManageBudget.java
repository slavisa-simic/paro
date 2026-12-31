package rs.paro.user.application;

import rs.paro.shopping.application.CompareBasket;
import rs.paro.shopping.domain.BasketItem;
import rs.paro.shopping.domain.ShoppingPlan;
import rs.paro.user.domain.MonthlyBudget;
import rs.paro.user.domain.Purchase;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

public class ManageBudget {
    private final BudgetStore store;
    private final CompareBasket comparison;
    private final Clock clock;

    public ManageBudget(BudgetStore store, CompareBasket comparison, Clock clock) {
        this.store = store;
        this.comparison = comparison;
        this.clock = clock;
    }

    public MonthlyBudget overview(long ownerId, YearMonth month) {
        if (month == null) {
            month = YearMonth.now(clock);
        }
        LocalDate start = month.atDay(1);
        BigDecimal limit = store.limit(ownerId, start);
        List<Purchase> purchases = store.purchases(ownerId, start, month.atEndOfMonth());
        return MonthlyBudget.calculate(month, limit, purchases);
    }

    public void setLimit(long ownerId, YearMonth month, BigDecimal amount) {
        store.setLimit(ownerId, month.atDay(1), amount);
    }

    public boolean confirm(long ownerId, UUID confirmationId, List<BasketItem> items, BigDecimal actualAmount) {
        if (store.alreadyConfirmed(ownerId, confirmationId)) {
            return true;
        }
        var bestPlan = comparison.compare(items).bestPlan();
        if (bestPlan.isEmpty()) {
            return false;
        }
        ShoppingPlan plan = bestPlan.get();
        String markets = plan.purchases().stream().map(ShoppingPlan.Purchase::market)
                .collect(Collectors.joining(" + "));
        Purchase purchase = new Purchase(LocalDate.now(clock), markets, items.size(), plan.total(), actualAmount);
        store.record(ownerId, confirmationId, purchase);
        return true;
    }
}
