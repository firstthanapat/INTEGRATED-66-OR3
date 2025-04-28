package sit.int221.backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import sit.int221.backend.entities.Product;

public interface ProductRepository extends JpaRepository<Product, Integer> {
}