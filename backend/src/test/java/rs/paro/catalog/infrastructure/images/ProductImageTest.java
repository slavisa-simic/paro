package rs.paro.catalog.infrastructure.images;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import rs.paro.catalog.application.ImportProductImages;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.file.Path;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class ProductImageTest {

    @Test
    void savesOneWebpPerBarcode(@TempDir Path folder) throws Exception {
        var png = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(20, 10, BufferedImage.TYPE_INT_RGB), "png", png);

        var files = new ImageFiles(folder.toString());
        var importer = new ImportProductImages(code -> Optional.of(png.toByteArray()), files);
        String barcode = "0000038381416";

        assertThat(importer.importIfMissing(barcode)).isTrue();
        assertThat(importer.importIfMissing(barcode)).isFalse();
        var photo = ImageIO.read(folder.resolve(barcode + ".webp").toFile());
        assertThat(photo.getWidth()).isEqualTo(20);
    }
}
