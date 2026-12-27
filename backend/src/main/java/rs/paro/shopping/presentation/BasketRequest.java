package rs.paro.shopping.presentation;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import rs.paro.shopping.domain.BasketItem;

import java.util.List;

public record BasketRequest(@NotNull List<@NotNull @Valid Item> items) {

    public record Item(@NotNull @Pattern(regexp = "[0-9]{13}") String barcode, @Positive int quantity) {
    }

    List<BasketItem> toBasketItems() {
        return items.stream()
                .map(item -> new BasketItem(item.barcode(), item.quantity()))
                .toList();
    }
}
