package rs.paro.catalog.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface PriceListFormatRepository extends JpaRepository<PriceListFormat, String> {
}
