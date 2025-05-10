package sit.int221.backend.services;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import sit.int221.backend.dtos.SaleitemRequestDTO;
import sit.int221.backend.entities.Brand;
import sit.int221.backend.entities.Saleitem;
import sit.int221.backend.exceptions.ItemNotFoundException;
import sit.int221.backend.exceptions.SaleItemCreateException;
import sit.int221.backend.repositories.BrandRepository;
import sit.int221.backend.repositories.SaleitemRepository;




@Service
public class SaleitemService {
    @Autowired
    private SaleitemRepository saleitemRepository;
    @Autowired
    private BrandRepository brandRepository;
    @Autowired
    private ModelMapper modelMapper;

    public SaleitemService(SaleitemRepository saleitemRepository) {
        this.saleitemRepository = saleitemRepository;
    }

    public List<Saleitem> getAllSaleitem() {
        return saleitemRepository.findAll();
    }

    public Saleitem getSaleItemById(Integer id) {
        return saleitemRepository.findById(id)
                .orElseThrow(() -> new ItemNotFoundException("Sale item id " + id + " does not exist"));
    }

    public Saleitem createSaleItem(SaleitemRequestDTO request) {
        try {
            Brand brand = brandRepository.findById(request.getBrand().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Brand not found"));

            Saleitem saleitem = modelMapper.map(request, Saleitem.class);
            saleitem.setBrand(brand);
            saleitem.setCreatedOn(Instant.now());
            saleitem.setUpdatedOn(Instant.now());

            return saleitemRepository.save(saleitem);
        } catch (Exception e) {
            throw new SaleItemCreateException("Failed to create sale item: " + e.getMessage());
        }
    }

    public Saleitem updateSaleItem(Integer id, SaleitemRequestDTO request) {
        // Check if sale item exists
        Saleitem existingSaleitem = saleitemRepository.findById(id)
                .orElseThrow(() -> new ItemNotFoundException("Sale item id " + id + " does not exist"));

        // Check if brand exists
        Brand brand = brandRepository.findById(request.getBrand().getId())
                .orElseThrow(() -> new ItemNotFoundException("Brand id " + request.getBrand().getId() + " does not exist"));

        // Validate and trim text fields
        if (request.getModel() != null) {
            request.setModel(request.getModel().trim());
        }
        if (request.getDescription() != null) {
            request.setDescription(request.getDescription().trim());
        }
        if (request.getColor() != null) {
            request.setColor(request.getColor().trim());
        }

        // Update all editable fields while preserving createdOn
        Instant createdOn = existingSaleitem.getCreatedOn();
        existingSaleitem.setBrand(brand);
        existingSaleitem.setModel(request.getModel());
        existingSaleitem.setPrice(request.getPrice());
        existingSaleitem.setDescription(request.getDescription());
        existingSaleitem.setRamGb(request.getRamGb());    // Changed from setRam
        existingSaleitem.setScreenSizeInch(BigDecimal.valueOf(request.getScreenSizeInch()));  // Changed from setScreenSize
        existingSaleitem.setStorageGb(request.getStorageGb()); // Changed from setStorage
        existingSaleitem.setColor(request.getColor());
        existingSaleitem.setQuantity(request.getQuantity());
        existingSaleitem.setCreatedOn(createdOn);
        existingSaleitem.setUpdatedOn(Instant.now());

        try {
            return saleitemRepository.save(existingSaleitem);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Failed to update sale item: " + e.getMessage());
        }
    }

    public void deleteSaleItemById(Integer id) {
    Saleitem saleitem = saleitemRepository.findById(id)
        .orElseThrow(() -> new ItemNotFoundException("Sale item with id " + id + " not found"));
    saleitemRepository.delete(saleitem);
}




}
