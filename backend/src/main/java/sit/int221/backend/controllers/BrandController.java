package sit.int221.backend.controllers;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
    @GetMapping("/v1/brands/all")
    public List<BrandResponseDTO> getAllBrandsField() {
        return brandService.getAllBrands().stream()
                .map(brand -> modelMapper.map(brand, BrandResponseDTO.class))
                .toList();
    }
    @GetMapping("/v1/brands/{id}")
    public BrandbyIdDTO getBrandById(@PathVariable Integer id) {
        return modelMapper.map(brandService.getBrandById(id), BrandbyIdDTO.class);
    }
    @PostMapping("/v1/brands")
    public ResponseEntity<BrandbyIdDTO> createBrand(@RequestBody BrandRequestDTO brandRequestDTO) {
        Brand brand = modelMapper.map(brandRequestDTO, Brand.class);
        Brand savedBrand = brandService.createBrand(brand);
        BrandbyIdDTO response = modelMapper.map(savedBrand, BrandbyIdDTO.class);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    
    @PutMapping("/v1/brands/{id}")
    public ResponseEntity<BrandbyIdDTO> updateBrand(@PathVariable Integer id, @RequestBody BrandRequestDTO brandRequestDTO) {
        Brand updatedBrand = brandService.updateBrand(id, brandRequestDTO);
        BrandbyIdDTO response = modelMapper.map(updatedBrand, BrandbyIdDTO.class);
    return ResponseEntity.ok(response);
}



}
