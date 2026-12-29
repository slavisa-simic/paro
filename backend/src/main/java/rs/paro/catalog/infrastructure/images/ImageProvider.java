package rs.paro.catalog.infrastructure.images;

import java.net.URI;

enum ImageProvider {
    FOOD("Open Food Facts", "openfoodfacts.org"),
    BEAUTY("Open Beauty Facts", "openbeautyfacts.org"),
    PET_FOOD("Open Pet Food Facts", "openpetfoodfacts.org"),
    OTHER("Open Products Facts", "openproductsfacts.org"),
    MAXI("Maxi", "maxi.rs");

    private final String name;
    private final String domain;

    ImageProvider(String name, String domain) {
        this.name = name;
        this.domain = domain;
    }

    String displayName() {
        return name;
    }

    String productUrl(String barcode, String maxiId) {
        if (this == MAXI) {
            return maxiId == null ? "https://www.maxi.rs/" : "https://www.maxi.rs/p/" + maxiId;
        }
        String code = barcode.startsWith("00000") ? barcode.substring(5) : barcode;
        return "https://world." + domain + "/product/" + code;
    }

    static ImageProvider from(URI url) {
        if (!"https".equals(url.getScheme()) || url.getPort() != -1 || url.getUserInfo() != null) {
            throw new IllegalArgumentException("Neispravna adresa slike.");
        }
        return switch (url.getHost()) {
            case "images.openfoodfacts.org", "openfoodfacts-images.s3.eu-west-3.amazonaws.com" -> FOOD;
            case "images.openbeautyfacts.org" -> BEAUTY;
            case "images.openpetfoodfacts.org" -> PET_FOOD;
            case "images.openproductsfacts.org" -> OTHER;
            case "static.maxi.rs" -> MAXI;
            case null, default -> throw new IllegalArgumentException("Nepoznat izvor fotografije.");
        };
    }
}
