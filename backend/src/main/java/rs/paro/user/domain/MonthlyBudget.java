package rs.paro.user.domain;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

public record MonthlyBudget(YearMonth month, BigDecimal limit, BigDecimal spent,
                            BigDecimal remaining, List<Purchase> purchases) {

    public static MonthlyBudget calculate(YearMonth month, BigDecimal limit, List<Purchase> purchases) {
        BigDecimal spent = BigDecimal.ZERO;
        for (Purchase purchase : purchases) {
            spent = spent.add(purchase.paid());
        }
        BigDecimal remaining = limit == null ? null : limit.subtract(spent);
        return new MonthlyBudget(month, limit, spent, remaining, purchases);
    }
}
