package rs.paro.user.infrastructure;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import rs.paro.user.domain.Purchase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "confirmed_purchases")
class PurchaseEntity {
    @Id
    private Long id;
    private long ownerId;
    private UUID confirmationId;
    private LocalDate purchasedOn;
    private String markets;
    private int itemCount;
    @Column(precision = 24, scale = 2)
    private BigDecimal estimatedAmount;
    @Column(precision = 14, scale = 2)
    private BigDecimal actualAmount;

    Purchase toPurchase() {
        return new Purchase(purchasedOn, markets, itemCount, estimatedAmount, actualAmount);
    }
}
