package rs.paro.shopping.domain;

public record BasketItem(String barcode, int quantity) {

    public BasketItem {
        if (barcode == null || barcode.isBlank()) {
            throw new IllegalArgumentException("Barkod je obavezan.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Količina mora biti veća od nule.");
        }
    }
}
