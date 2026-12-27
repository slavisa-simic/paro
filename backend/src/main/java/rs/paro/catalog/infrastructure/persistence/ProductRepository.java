package rs.paro.catalog.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

interface ProductRepository extends JpaRepository<Product, String> {

    @Query("""
            select p from Product p
            where :query = ''
               or locate(lower(:query), lower(p.name)) > 0
               or locate(lower(:query), lower(p.brand)) > 0
               or locate(:query, p.barcode) > 0
            order by lower(p.name), p.barcode
            """)
    Page<Product> search(@Param("query") String query, Pageable pageable);
}
