package sit.int221.backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import sit.int221.backend.entities.SaleitemImage;

import java.util.List;
import java.util.Optional;

@Repository
public interface SaleitemImageRepository extends JpaRepository<SaleitemImage, Integer> {
    
    List<SaleitemImage> findBySaleitemIdOrderBySortOrderAsc(Integer saleitemId);
    
    Optional<SaleitemImage> findBySaleitemIdAndIsPrimaryTrue(Integer saleitemId);
    
    @Query("SELECT si FROM SaleitemImage si WHERE si.saleitem.id = :saleitemId ORDER BY si.isPrimary DESC, si.sortOrder ASC")
    List<SaleitemImage> findImagesBySaleitemIdOrdered(@Param("saleitemId") Integer saleitemId);
    
    void deleteBySaleitemId(Integer saleitemId);
    
    boolean existsBySaleitemIdAndIsPrimaryTrue(Integer saleitemId);
    
    Optional<SaleitemImage> findBySaleitemIdAndFileName(Integer saleitemId, String fileName);
}

