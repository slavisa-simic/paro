package rs.paro.user.application;

import rs.paro.user.domain.Purchase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface BudgetStore {
    BigDecimal limit(long ownerId, LocalDate monthStart);

    void setLimit(long ownerId, LocalDate monthStart, BigDecimal amount);

    List<Purchase> purchases(long ownerId, LocalDate from, LocalDate to);

    boolean alreadyConfirmed(long ownerId, UUID confirmationId);

    void record(long ownerId, UUID confirmationId, Purchase purchase);
}
