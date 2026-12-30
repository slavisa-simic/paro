package rs.paro.catalog.presentation;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import rs.paro.catalog.application.PriceListStatus;
import rs.paro.catalog.application.PriceListStore;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@RestController
public class PriceListController {

    private final PriceListStore lists;
    private final Clock clock;

    public PriceListController(PriceListStore lists, Clock clock) {
        this.lists = lists;
        this.clock = clock;
    }

    @GetMapping("/api/price-lists")
    public List<PriceListStatus> statuses() {
        return lists.statuses(LocalDate.now(clock));
    }
}
