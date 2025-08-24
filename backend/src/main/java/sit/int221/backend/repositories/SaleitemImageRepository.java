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
    
    List<SaleitemImage> findBySaleitemIdOrderByImageViewOrderAsc(Integer saleitemId);
    
    Optional<SaleitemImage> findBySaleitemIdAndIsPrimaryTrue(Integer saleitemId);
    
    @Query("SELECT si FROM SaleitemImage si WHERE si.saleitem.id = :saleitemId ORDER BY si.imageViewOrder ASC")
    List<SaleitemImage> findImagesBySaleitemIdOrdered(@Param("saleitemId") Integer saleitemId);
    
    void deleteBySaleitemId(Integer saleitemId);
    
    boolean existsBySaleitemIdAndIsPrimaryTrue(Integer saleitemId);
    
    Optional<SaleitemImage> findBySaleitemIdAndFileName(Integer saleitemId, String fileName);
    
    @Query("SELECT COUNT(si) FROM SaleitemImage si WHERE si.saleitem.id = :saleitemId")
    long countBySaleitemId(@Param("saleitemId") Integer saleitemId);
    
    @Query("SELECT MAX(si.imageViewOrder) FROM SaleitemImage si WHERE si.saleitem.id = :saleitemId")
    Integer findMaxImageViewOrderBySaleitemId(@Param("saleitemId") Integer saleitemId);
}

