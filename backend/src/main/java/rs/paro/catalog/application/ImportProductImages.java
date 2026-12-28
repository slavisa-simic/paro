package rs.paro.catalog.application;

import java.io.IOException;

public class ImportProductImages {

    private final ImageSource source;
    private final ImageStorage storage;

    public ImportProductImages(ImageSource source, ImageStorage storage) {
        this.source = source;
        this.storage = storage;
    }

    public boolean importIfMissing(String barcode) throws IOException, InterruptedException {
        if (storage.find(barcode).isPresent()) {
            return false;
        }
        var photo = source.download(barcode);
        if (photo.isEmpty()) {
            return false;
        }

        storage.save(barcode, photo.get());
        return true;
    }
}
