package rs.paro.catalog.infrastructure.images;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import rs.paro.catalog.application.ImageStorage;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

@Component
class ImageFiles implements ImageStorage {

    private final Path directory;

    ImageFiles(@Value("${paro.images.directory}") String directory) {
        this.directory = Path.of(directory);
    }

    private Path file(String barcode) {
        if (!barcode.matches("[0-9]{13}")) {
            throw new IllegalArgumentException("Neispravan barkod za fotografiju.");
        }
        return directory.resolve(barcode + ".webp");
    }

    @Override
    public Optional<Path> find(String barcode) {
        Path path = file(barcode);
        return Files.isRegularFile(path) ? Optional.of(path) : Optional.empty();
    }

    @Override
    public void save(String barcode, byte[] bytes) throws IOException {
        Path target = file(barcode);
        var image = ImageIO.read(new ByteArrayInputStream(bytes));
        if (image == null) {
            throw new IOException("Nepoznat format slike.");
        }

        Files.createDirectories(directory);
        // Fotografija je dostupna tek kad je ceo fajl zapisan.
        Path temp = Files.createTempFile(directory, barcode, ".part");
        try {
            if (!ImageIO.write(image, "webp", temp.toFile())) {
                throw new IOException("WebP konverzija nije dostupna.");
            }
            Files.move(temp, target);
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
