package rs.paro.catalog.infrastructure;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import rs.paro.catalog.application.PriceListSource;
import rs.paro.catalog.application.PriceListStore;
import rs.paro.catalog.application.ProductReader;
import rs.paro.catalog.application.RefreshPriceList;

import java.io.IOException;
import java.net.URI;
import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

@Profile("daily")
@Configuration(proxyBeanMethods = false)
@EnableScheduling
class DailyPriceJob {

    private static final Logger log = LoggerFactory.getLogger(DailyPriceJob.class);

    private final ProductReader products;
    private final RefreshPriceList updater;
    private final TaskScheduler scheduler;
    private final Clock clock;
    private final Map<String, URI> sources = new LinkedHashMap<>();

    DailyPriceJob(ProductReader products, PriceListSource source, PriceListStore store,
                  TaskScheduler scheduler, Clock clock,
                  @Value("${paro.daily.gomex}") URI gomex,
                  @Value("${paro.daily.maxi}") URI maxi,
                  @Value("${paro.daily.univerexport}") URI univerexport) {
        this.products = products;
        this.updater = new RefreshPriceList(source, store, clock);
        this.scheduler = scheduler;
        this.clock = clock;
        sources.put("Gomex doo", gomex);
        sources.put("Maxi", maxi);
        sources.put("UNIVEREXPORT - L", univerexport);
    }

    @EventListener(ApplicationReadyEvent.class)
    void onStart() {
        scheduler.schedule(this::refresh, clock.instant());
    }

    @Scheduled(cron = "${paro.daily.cron}", zone = "Europe/Belgrade")
    void refresh() {
        Set<String> barcodes = Set.copyOf(products.barcodes());
        if (barcodes.isEmpty()) {
            log.warn("Katalog je prazan. Za prvi uvoz uključi i profil demo.");
            return;
        }
        for (var source : sources.entrySet()) {
            String format = source.getKey();
            try {
                int count = updater.refresh(format, source.getValue(), barcodes);
                log.info("Proveren cenovnik za {}. Cene za {} od {} proizvoda.", format, count, barcodes.size());
            } catch (IOException | RuntimeException ex) {
                log.warn("Provera nije uspela za {}. {}", format, ex.getMessage());
            }
        }
    }
}
