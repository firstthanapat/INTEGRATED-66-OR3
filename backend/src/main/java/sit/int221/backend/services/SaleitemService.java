package sit.int221.backend.services;

import java.time.Instant;
import java.util.List;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import sit.int221.backend.dtos.SaleitemRequestDTO;
import sit.int221.backend.entities.Brand;
import sit.int221.backend.entities.Saleitem;
import sit.int221.backend.exceptions.ItemNotFoundException;
import sit.int221.backend.exceptions.SaleItemCreateException;
import sit.int221.backend.repositories.SaleitemRepository;
import sit.int221.backend.repositories.BrandRepository;
import org.modelmapper.ModelMapper;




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
        // ตรวจสอบว่า saleitem ที่จะ update มีอยู่จริง
        Saleitem existingSaleitem = saleitemRepository.findById(id)
                .orElseThrow(() -> new ItemNotFoundException("Sale item id " + id + " does not exist"));

        // ดึง brand จากฐานข้อมูล
        Brand brand = brandRepository.findById(request.getBrand().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Brand not found"));

        // map DTO → Entity โดยเก็บค่า createdOn เดิมไว้
        Instant createdOn = existingSaleitem.getCreatedOn();
        modelMapper.map(request, existingSaleitem);

        // set brand และ timestamps
        existingSaleitem.setBrand(brand);
        existingSaleitem.setCreatedOn(createdOn);  // คงค่า createdOn เดิม
        existingSaleitem.setUpdatedOn(Instant.now());  // อัพเดท updatedOn

        // save และ return
        return saleitemRepository.save(existingSaleitem);
    }





}
