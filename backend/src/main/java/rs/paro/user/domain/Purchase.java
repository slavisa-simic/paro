package rs.paro.user.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Purchase(LocalDate purchasedOn, String markets, int itemCount,
                       BigDecimal estimatedAmount, BigDecimal actualAmount) {
    public BigDecimal paid() {
        return actualAmount == null ? estimatedAmount : actualAmount;
    }
}
