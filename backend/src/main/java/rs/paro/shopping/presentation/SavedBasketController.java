package rs.paro.shopping.presentation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import rs.paro.shopping.application.SavedBasket;
import rs.paro.shopping.application.SavedBaskets;
import rs.paro.shopping.domain.BasketItem;
import rs.paro.shopping.presentation.BasketRequest.Item;
import rs.paro.user.application.Accounts;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/lists")
public class SavedBasketController {
    private final Accounts accounts;
    private final SavedBaskets baskets;

    public SavedBasketController(Accounts accounts, SavedBaskets baskets) {
        this.accounts = accounts;
        this.baskets = baskets;
    }

    @GetMapping
    public List<SavedBasket> all(Principal user) {
        return baskets.all(ownerId(user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SavedBasket> find(Principal user, @PathVariable long id) {
        return ResponseEntity.of(baskets.find(ownerId(user), id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SavedBasket create(Principal user, @Valid @RequestBody Input input) {
        return baskets.create(ownerId(user), input.name(), input.toItems());
    }

    @PutMapping("/{id}")
    public ResponseEntity<SavedBasket> update(Principal user, @PathVariable long id, @Valid @RequestBody Input input) {
        return ResponseEntity.of(baskets.update(ownerId(user), id, input.name(), input.toItems()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(Principal user, @PathVariable long id) {
        return baskets.delete(ownerId(user), id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    private long ownerId(Principal user) {
        return accounts.find(user.getName()).id();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public void invalidItems() {
    }

    public record Input(@NotBlank @Size(max = 80) String name,
                        @NotEmpty List<@NotNull @Valid Item> items) {
        List<BasketItem> toItems() {
            return new BasketRequest(items).toBasketItems();
        }
    }
}
