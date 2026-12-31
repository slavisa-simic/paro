package rs.paro.user.application;

import java.util.List;

public interface Favorites {
    List<String> barcodes(long ownerId);

    void add(long ownerId, String barcode);

    void remove(long ownerId, String barcode);
}
