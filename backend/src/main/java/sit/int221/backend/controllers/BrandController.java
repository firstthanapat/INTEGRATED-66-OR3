package sit.int221.backend.controllers;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import sit.int221.backend.dtos.BrandDTO;
import sit.int221.backend.dtos.BrandRequestDTO;
import sit.int221.backend.dtos.BrandResponseDTO;
import sit.int221.backend.dtos.BrandbyIdDTO;
import sit.int221.backend.entities.Brand;
import sit.int221.backend.services.BrandService;

@RestController
@RequestMapping("/itb-mshop")
public class BrandController {
    @Autowired
    private BrandService brandService;
    @Autowired
    private ModelMapper modelMapper;

    @GetMapping("/v1/brands")
    public List<BrandDTO> getAllBrands() {
        return brandService.getAllBrands().stream()
                .map(brand -> modelMapper.map(brand, BrandDTO.class))
                .toList();
    }
    @GetMapping("/v1/brands/{id}")
    public BrandbyIdDTO getBrandById(@PathVariable Integer id) {
        return modelMapper.map(brandService.getBrandById(id), BrandbyIdDTO.class);
    }

    @PostMapping("/v1/brands")
    public ResponseEntity<BrandResponseDTO> createBrand(@RequestBody BrandRequestDTO brandRequestDTO) {
        Brand brand = modelMapper.map(brandRequestDTO, Brand.class);
        Brand savedBrand = brandService.createBrand(brand);
        BrandResponseDTO response = modelMapper.map(savedBrand, BrandResponseDTO.class);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/v1/brands/{id}")
    public ResponseEntity<BrandResponseDTO> updateBrand(@PathVariable Integer id, @RequestBody BrandRequestDTO brandRequestDTO) {
        Brand updatedBrand = brandService.updateBrand(id, brandRequestDTO);
        BrandResponseDTO response = modelMapper.map(updatedBrand, BrandResponseDTO.class);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/v1/brands/{id}")
    public ResponseEntity<Void> deleteBrand(@PathVariable Integer id) {
        brandService.deleteBrand(id);
        return ResponseEntity.noContent().build();
    }

}
