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
        join s.brand b
        where
            (:brandsEmpty = true or b.name in :brands)
        and (
            :storagesEmpty = true
            or s.storageGb in :nonNullStorages
            or (:includeNullStorage = true and s.storageGb is null)
        )
        and (
            (:lower is null and :upper is null)
            or (:lower is not null and :upper is null and s.price = :lower)
            or (:lower is not null and :upper is not null and s.price between :lower and :upper)
            or (:lower is null and :upper is not null and s.price <= :upper)
        )
        """)
    Page<Saleitem> search(
        @Param("brands") List<String> brands,
        @Param("brandsEmpty") boolean brandsEmpty,
        @Param("nonNullStorages") List<Integer> nonNullStorages,
        @Param("includeNullStorage") boolean includeNullStorage,
        @Param("storagesEmpty") boolean storagesEmpty,
        @Param("lower") Integer lower,
        @Param("upper") Integer upper,
        Pageable pageable
    );

    @Query("""
        select s from Saleitem s
        where
            (:brandsEmpty = true or s.brand.name in :brands)
        and (
            :storagesEmpty = true
            or (
                case 
                    when 'Not specified' in :storageSizes then 
                        (CONCAT(s.storageGb, 'Gb') in :storageSizes or s.storageGb is null)
                    else 
                        CONCAT(s.storageGb, 'Gb') in :storageSizes
                end
            )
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

    // Removed: FE will derive distinct storage sizes from existing list endpoint
}