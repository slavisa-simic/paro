package rs.paro.catalog.presentation;

import org.springframework.core.io.FileSystemResource;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import rs.paro.catalog.application.ImageStorage;

import java.time.Duration;

@RestController
public class ProductImageController {

    private final ImageStorage files;

    public ProductImageController(ImageStorage files) {
        this.files = files;
    }

    @GetMapping(value = "/images/{barcode:[0-9]{13}}.webp", produces = "image/webp")
    public ResponseEntity<FileSystemResource> image(@PathVariable String barcode) {
        var file = files.find(barcode);
        if (file.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .cacheControl(CacheControl.maxAge(Duration.ofDays(1)).cachePrivate())
                .body(new FileSystemResource(file.get()));
    }
}
