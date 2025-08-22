package sit.int221.backend.repositories;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import sit.int221.backend.entities.Saleitem;

public interface SaleitemRepository extends JpaRepository<Saleitem, Integer>, JpaSpecificationExecutor<Saleitem> {
    
    Page<Saleitem> findByBrandNameIn(List<String> brandNames, Pageable pageable);

    Page<Saleitem> findAll(Pageable pageable);
    
    @Query(value = "SELECT * FROM saleitem WHERE description LIKE %:searchKeyword% OR model LIKE %:searchKeyword% OR color LIKE %:searchKeyword%", nativeQuery = true)
    Page<Saleitem> findBySearchKeyword(@Param("searchKeyword") String searchKeyword, Pageable pageable);
}