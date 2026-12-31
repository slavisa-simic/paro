package rs.paro.user.presentation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import rs.paro.user.application.Accounts;
import rs.paro.user.application.ManageBudget;
import rs.paro.user.domain.MonthlyBudget;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.YearMonth;

@RestController
@RequestMapping("/api/budget")
public class BudgetController {
    private final Accounts accounts;
    private final ManageBudget budget;

    public BudgetController(Accounts accounts, ManageBudget budget) {
        this.accounts = accounts;
        this.budget = budget;
    }

    @GetMapping
    public MonthlyBudget overview(Principal user, @RequestParam(required = false) YearMonth month) {
        return budget.overview(accounts.find(user.getName()).id(), month);
    }

    @PutMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void setLimit(Principal user, @Valid @RequestBody Limit input) {
        budget.setLimit(accounts.find(user.getName()).id(), input.month(), input.amount());
    }

    public record Limit(@NotNull YearMonth month, @NotNull @Positive @Digits(integer = 12, fraction = 2) BigDecimal amount) {
    }
}
