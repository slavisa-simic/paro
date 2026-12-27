package rs.paro.catalog.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

interface ProductRepository extends JpaRepository<Product, String> {
}
