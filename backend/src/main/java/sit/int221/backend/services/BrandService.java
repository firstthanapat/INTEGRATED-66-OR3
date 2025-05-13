package sit.int221.backend.services;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sit.int221.backend.entities.Brand;
import sit.int221.backend.exceptions.BrandNotFoundException;
import sit.int221.backend.exceptions.DuplicateBrandNameException;
import sit.int221.backend.repositories.BrandRepository;

import java.util.List;

@Service
public class BrandService {
    @Autowired
    private BrandRepository brandRepository;

    public List<Brand> getAllBrands() {
        return brandRepository.findAll();
    }

    public Brand getBrandById(Integer id) {
        return brandRepository.findById(id)
                .orElseThrow(() -> new BrandNotFoundException("Brand id " + id + " does not exist"));
    }

    public Brand createBrand(Brand brand) {
        // Check for duplicate name
        if (brandRepository.existsByName(brand.getName())) {
            throw new DuplicateBrandNameException("Brand name '" + brand.getName() + "' already exists");
        }

        try {
            return brandRepository.save(brand);
        } catch (Exception e) {
            throw new RuntimeException("Failed to create brand", e);
        }
    }

}
