package sit.int221.backend.services;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import sit.int221.backend.dtos.BrandRequestDTO;
import sit.int221.backend.entities.Brand;
import sit.int221.backend.exceptions.BrandNotFoundException;
import sit.int221.backend.exceptions.DuplicateBrandNameException;
import sit.int221.backend.repositories.BrandRepository;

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

    public Brand updateBrand(Integer id, BrandRequestDTO dto) {
    Brand existing = brandRepository.findById(id)
            .orElseThrow(() -> new BrandNotFoundException("Brand not found"));

    // ตรวจสอบชื่อซ้ำแบบ case insensitive ด้วย existsByName + filter 
    if (!existing.getName().equalsIgnoreCase(dto.getName())) {
        List<Brand> brands = brandRepository.findAll();
        boolean duplicate = brands.stream()
            .anyMatch(b -> b.getName().equalsIgnoreCase(dto.getName()));
        if (duplicate) {
            throw new DuplicateBrandNameException("Duplicate name");
        }
    }

    // Update
    existing.setName(dto.getName().trim());
    existing.setWebsiteUrl(dto.getWebsiteUrl() != null ? dto.getWebsiteUrl().trim() : null);
    existing.setIsActive(dto.getIsActive());
    existing.setCountryOfOrigin(dto.getCountryOfOrigin() != null ? dto.getCountryOfOrigin().trim() : null);

    return brandRepository.save(existing);
}




}
