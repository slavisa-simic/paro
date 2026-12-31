package rs.paro.shopping.application;

import rs.paro.shopping.domain.BasketItem;

import java.util.List;
import java.util.Optional;

public interface SavedBaskets {
    List<SavedBasket> all(long ownerId);

    Optional<SavedBasket> find(long ownerId, long id);

    SavedBasket create(long ownerId, String name, List<BasketItem> items);

    Optional<SavedBasket> update(long ownerId, long id, String name, List<BasketItem> items);

    boolean delete(long ownerId, long id);
}
