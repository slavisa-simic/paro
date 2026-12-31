package rs.paro.shopping.application;

import rs.paro.shopping.domain.BasketItem;

import java.util.List;

public record SavedBasket(long id, String name, List<BasketItem> items) {
}
