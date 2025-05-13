package sit.int221.backend.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import sit.int221.backend.entities.Brand;

public interface BrandRepository extends JpaRepository<Brand, Integer> {
    boolean existsByName(String name);

}