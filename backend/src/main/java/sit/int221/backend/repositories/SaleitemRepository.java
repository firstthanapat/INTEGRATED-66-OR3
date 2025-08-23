package sit.int221.backend.repositories;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import sit.int221.backend.entities.Saleitem;

public interface SaleitemRepository extends JpaRepository<Saleitem, Integer> {
    

    Page<Saleitem> findByBrandNameIn(List<String> brandNames, Pageable pageable);

    Page<Saleitem> findAll(Pageable pageable);

    @Query("""
        select s from Saleitem s
        where
            (:brandsEmpty = true or s.brand.name in :brands)
        and (
            :storagesEmpty = true
            or CONCAT(s.storageGb, 'Gb') in :storageSizes
            or (:includeNotSpecified = true and s.storageGb is null)
        )
        and (
            (:minPrice is null and :maxPrice is null)
            or (:minPrice is not null and :maxPrice is null and s.price = :minPrice)
            or (:minPrice is not null and :maxPrice is not null and s.price between :minPrice and :maxPrice)
            or (:minPrice is null and :maxPrice is not null and s.price <= :maxPrice)
        )
        """)
    Page<Saleitem> searchV2(
        @Param("brands") List<String> brands,
        @Param("brandsEmpty") boolean brandsEmpty,
        @Param("storageSizes") List<String> storageSizes,
        @Param("includeNotSpecified") boolean includeNotSpecified,
        @Param("storagesEmpty") boolean storagesEmpty,
        @Param("minPrice") Integer minPrice,
        @Param("maxPrice") Integer maxPrice,
        Pageable pageable
    );

   
}