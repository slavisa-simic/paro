package rs.paro.shopping.presentation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import rs.paro.shopping.presentation.BasketRequest.Item;
import rs.paro.user.application.Accounts;
import rs.paro.user.application.ManageBudget;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.List;
import java.util.UUID;

@RestController
public class PurchaseController {
    private final Accounts accounts;
    private final ManageBudget budget;

    public PurchaseController(Accounts accounts, ManageBudget budget) {
        this.accounts = accounts;
        this.budget = budget;
    }

    @PostMapping("/api/purchases")
    public ResponseEntity<Void> confirm(Principal user, @Valid @RequestBody Confirmation input) {
        long ownerId = accounts.find(user.getName()).id();
        var items = new BasketRequest(input.items()).toBasketItems();
        boolean confirmed = budget.confirm(ownerId, input.confirmationId(), items, input.actualAmount());
        return confirmed ? ResponseEntity.noContent().build() : ResponseEntity.unprocessableEntity().build();
    }

    public record Confirmation(@NotNull UUID confirmationId, @NotEmpty List<@NotNull @Valid Item> items,
                               @Positive @Digits(integer = 12, fraction = 2) BigDecimal actualAmount) {
    }
}
