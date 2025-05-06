package sit.int221.backend.controllers;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import sit.int221.backend.dtos.SaleItemDetailDTO;
import sit.int221.backend.dtos.SaleitemDTO;
import sit.int221.backend.entities.Saleitem;
import sit.int221.backend.services.SaleitemService;
import sit.int221.backend.dtos.SaleitemRequestDTO;

@CrossOrigin(origins = "*", allowedHeaders = "*")
@RestController
@RequestMapping("/itb-mshop")
public class SaleitemController {
    @Autowired
    private SaleitemService saleitemService;

    @Autowired
    private ModelMapper modelMapper;

    @GetMapping("/v1/sale-items")
    public List<SaleitemDTO> getAllSaleitem() {
        return saleitemService.getAllSaleitem().stream()
                .map(item -> modelMapper.map(item, SaleitemDTO.class))
                .toList();
    }

    @GetMapping("/v1/sale-items/{id}")
    public SaleItemDetailDTO getSaleItemById(@PathVariable Integer id) {
        Saleitem saleitem = saleitemService.getSaleItemById(id);
        return modelMapper.map(saleitem, SaleItemDetailDTO.class);
    }
    @PostMapping("/v1/sale-items")
    public ResponseEntity<SaleItemDetailDTO> createSaleItem(@RequestBody SaleitemRequestDTO saleitemRequestDTO) {
        Saleitem savedSaleitem = saleitemService.createSaleItem(saleitemRequestDTO);
        SaleItemDetailDTO responseDTO = modelMapper.map(savedSaleitem, SaleItemDetailDTO.class);
        return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
    }
}
