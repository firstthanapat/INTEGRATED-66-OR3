package sit.int221.backend.controllers;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import sit.int221.backend.dtos.BrandDTO;
import sit.int221.backend.services.BrandService;

import java.util.List;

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
}
