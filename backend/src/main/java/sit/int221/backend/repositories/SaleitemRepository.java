package sit.int221.backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import sit.int221.backend.entities.Saleitem;

public interface SaleitemRepository extends JpaRepository<Saleitem, Integer>, JpaSpecificationExecutor<Saleitem> {
}