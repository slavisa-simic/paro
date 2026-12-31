package rs.paro.user.infrastructure;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.transaction.annotation.Transactional;
import rs.paro.user.application.BudgetStore;
import rs.paro.user.domain.Purchase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

interface BudgetRepository extends Repository<PurchaseEntity, Long>, BudgetStore {
    @Override
    @Query(value = """
            SELECT amount FROM monthly_budgets WHERE owner_id = :ownerId AND month_start = :monthStart
            """, nativeQuery = true)
    BigDecimal limit(long ownerId, LocalDate monthStart);

    @Override
    @Transactional
    @Modifying
    @Query(value = """
            INSERT INTO monthly_budgets (owner_id, month_start, amount) VALUES (:ownerId, :monthStart, :amount)
            ON CONFLICT (owner_id, month_start) DO UPDATE SET amount = excluded.amount
            """, nativeQuery = true)
    void setLimit(long ownerId, LocalDate monthStart, BigDecimal amount);

    List<PurchaseEntity> findByOwnerIdAndPurchasedOnBetweenOrderByIdDesc(long ownerId, LocalDate from, LocalDate to);

    @Override
    default List<Purchase> purchases(long ownerId, LocalDate from, LocalDate to) {
        return findByOwnerIdAndPurchasedOnBetweenOrderByIdDesc(ownerId, from, to).stream()
                .map(PurchaseEntity::toPurchase).toList();
    }

    @Override
    @Query("select count(p) > 0 from PurchaseEntity p where p.ownerId = :ownerId and p.confirmationId = :confirmationId")
    boolean alreadyConfirmed(long ownerId, UUID confirmationId);

    @Override
    default void record(long ownerId, UUID confirmationId, Purchase purchase) {
        insert(ownerId, confirmationId, purchase.purchasedOn(), purchase.markets(), purchase.itemCount(),
                purchase.estimatedAmount(), purchase.actualAmount());
    }

    // I kada dva zahteva stignu istovremeno, baza prihvata samo prvi upis.
    @Transactional
    @Modifying
    @Query(value = """
            INSERT INTO confirmed_purchases
                (owner_id, confirmation_id, purchased_on, markets, item_count, estimated_amount, actual_amount)
            VALUES (:ownerId, :confirmationId, :date, :markets, :itemCount, :estimate, :actual)
            ON CONFLICT (owner_id, confirmation_id) DO NOTHING
            """, nativeQuery = true)
    void insert(long ownerId, UUID confirmationId, LocalDate date, String markets, int itemCount,
                BigDecimal estimate, BigDecimal actual);
}
