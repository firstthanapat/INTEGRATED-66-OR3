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
    
    // Query method สำหรับกรองตาม brand names
    Page<Saleitem> findByBrandNameIn(List<String> brandNames, Pageable pageable);
    
    // Query method สำหรับดึงข้อมูลทั้งหมดแบบมี pagination
    Page<Saleitem> findAll(Pageable pageable);
}