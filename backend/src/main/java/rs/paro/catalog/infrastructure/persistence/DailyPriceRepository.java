package rs.paro.catalog.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface DailyPriceRepository extends JpaRepository<DailyPrice, DailyPriceId> {
}
