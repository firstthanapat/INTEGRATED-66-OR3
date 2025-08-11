package sit.int221.backend.services;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import sit.int221.backend.dtos.SaleItemDetailDTO;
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

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Saleitem createSaleItem(SaleitemRequestDTO request) {
        try {
            // Manual validation for required fields
            if (request.getModel() == null || request.getModel().trim().isEmpty()) {
                throw new SaleItemCreateException("Model is required");
            }
            if (request.getBrand() == null || request.getBrand().getId() == null) {
                throw new SaleItemCreateException("Brand is required");
            }
            if (request.getDescription() == null || request.getDescription().trim().isEmpty()) {
                throw new SaleItemCreateException("Description is required");
            }
            if (request.getPrice() == null || request.getPrice() < 0) {
                throw new SaleItemCreateException("Price is required and must be >= 0");
            }
            if (request.getQuantity() != null && request.getQuantity() < 0) {
                throw new SaleItemCreateException("Quantity must be >= 0");
            }
            if (request.getRamGb() != null && request.getRamGb() < 0) {
                throw new SaleItemCreateException("RAM must be >= 0");
            }
            if (request.getStorageGb() != null && request.getStorageGb() < 0) {
                throw new SaleItemCreateException("Storage must be >= 0");
            }
            if (request.getScreenSizeInch() != null && request.getScreenSizeInch() < 0) {
                throw new SaleItemCreateException("Screen size must be >= 0");
            }

            Brand brand = brandRepository.findById(request.getBrand().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Brand not found"));

            Saleitem saleitem = modelMapper.map(request, Saleitem.class);
            saleitem.setBrand(brand);
            saleitem.setCreatedOn(Instant.now());
            saleitem.setUpdatedOn(Instant.now());

            // Convert empty string to null for color
            if (saleitem.getColor() != null && saleitem.getColor().trim().isEmpty()) {
                saleitem.setColor(null);
            }

            return saleitemRepository.save(saleitem);
        } catch (SaleItemCreateException e) {
            throw e;
        } catch (Exception e) {
            throw new SaleItemCreateException("Failed to create sale item: " + e.getMessage());
        }
    }

    public Saleitem updateSaleItem(Integer id, SaleitemRequestDTO request) {
        try {
            // Check if sale item exists
            Saleitem existingSaleitem = saleitemRepository.findById(id)
                    .orElseThrow(() -> new ItemNotFoundException("Sale item id " + id + " does not exist"));

            // Validate required fields
            if (request.getModel() == null || request.getModel().trim().isEmpty()) {
                throw new IllegalArgumentException("Model is required");
            }
            if (request.getBrand() == null || request.getBrand().getId() == null) {
                throw new IllegalArgumentException("Brand is required");
            }
            if (request.getDescription() == null || request.getDescription().trim().isEmpty()) {
                throw new IllegalArgumentException("Description is required");
            }
            if (request.getPrice() == null || request.getPrice() < 0) {
                throw new IllegalArgumentException("Price is required and must be >= 0");
            }

            // Check if brand exists
            Brand brand = brandRepository.findById(request.getBrand().getId())
                    .orElseThrow(() -> new ItemNotFoundException(
                            "Brand id " + request.getBrand().getId() + " does not exist"));

            // Update all editable fields
            existingSaleitem.setBrand(brand);
            existingSaleitem.setModel(request.getModel().trim());
            existingSaleitem.setPrice(request.getPrice());
            existingSaleitem.setDescription(request.getDescription().trim());

            // Set RAM to null if null or less than 0
            Integer ramGb = request.getRamGb();
            if (ramGb != null && ramGb >= 0) {
                existingSaleitem.setRamGb(ramGb);
            } else {
                existingSaleitem.setRamGb(null);
            }

            // Set Screen size to null if null or less than 0
            Double screenSize = request.getScreenSizeInch();
            if (screenSize == null || screenSize < 0) {
                existingSaleitem.setScreenSizeInch(null);
            } else {
                existingSaleitem.setScreenSizeInch(BigDecimal.valueOf(screenSize));
            }

            // Set Storage to null if null or less than 0
            Integer storageGb = request.getStorageGb();
            if (storageGb != null && storageGb >= 0) {
                existingSaleitem.setStorageGb(storageGb);
            } else {
                existingSaleitem.setStorageGb(null);
            }

            // Convert empty string to null for color
            String color = request.getColor();
            if (color != null && color.trim().isEmpty()) {
                color = null;
            }
            existingSaleitem.setColor(color);

            // Set quantity to 1 if null or less than 0
            Integer quantity = request.getQuantity();
            if (quantity == null || quantity <= 0) {
                quantity = 1;
            }
            existingSaleitem.setQuantity(quantity);

            existingSaleitem.setUpdatedOn(Instant.now());

            return saleitemRepository.save(existingSaleitem);
        } catch (ItemNotFoundException e) {
            throw e;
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

    public Object getSaleItemsV2(
        int page,
        int size,
        String sortField,
        String sortDirection,
        List<String> filterBrands,
        Integer filterMinPrice,
        Integer filterMaxPrice,
        List<String> filterStorageSizes
    ) {
        // Map sortField to the correct field name in the query
        String mappedSortField = sortField;
        if ("brandName".equals(sortField)) {
            mappedSortField = "brand.name";
        }
        
        Sort sort;
        if (mappedSortField != null && !mappedSortField.equals("id")) {
            // Sort by field ที่เลือก แล้วต่อด้วย id ascending เสมอ
            sort = Sort.by(
                new Sort.Order(Sort.Direction.fromString(sortDirection), mappedSortField),
                new Sort.Order(Sort.Direction.ASC, "id")
            );
        } else {
            // ถ้า sortField เป็น id หรือไม่ได้ส่งมา ให้ sort ตาม id อย่างเดียว
            sort = Sort.by(new Sort.Order(Sort.Direction.fromString(sortDirection), "id"));
        }
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Saleitem> result;

        // Prepare optional parameters for query method
        boolean brandsEmpty = (filterBrands == null || filterBrands.isEmpty());
        List<String> brandsParam = brandsEmpty ? java.util.Collections.emptyList() : filterBrands;

        // Process price filters (single pair per PBI)
        Integer minPrice = filterMinPrice;
        Integer maxPrice = filterMaxPrice;

        // Process storage size filters
        boolean storagesEmpty = (filterStorageSizes == null || filterStorageSizes.isEmpty());
        List<String> storageSizesParam = storagesEmpty ? java.util.Collections.emptyList() : filterStorageSizes;
        boolean includeNotSpecified = (filterStorageSizes != null) && filterStorageSizes.contains("Not specified");

        result = saleitemRepository.searchV2(
            brandsParam,
            brandsEmpty,
            storageSizesParam,
            includeNotSpecified,
            storagesEmpty,
            minPrice,
            maxPrice,
            pageable
        );

        List<SaleItemDetailDTO> content = result.getContent().stream()
                .map(item -> {
                    SaleItemDetailDTO dto = modelMapper.map(item, SaleItemDetailDTO.class);
                    dto.setBrandName(item.getBrand().getName());
                    return dto;
                })
                .collect(Collectors.toList());

        // Build response schema
        java.util.Map<String, Object> response = new java.util.LinkedHashMap<>();
        response.put("content", content);
        response.put("last", result.isLast());
        response.put("first", result.isFirst());
        response.put("totalPages", result.getTotalPages());
        response.put("totalElements", result.getTotalElements());
        response.put("size", result.getSize());
        response.put("sort", sortField + " " + sortDirection.toUpperCase());
        response.put("page", result.getNumber());
        return response;
    }

    // Removed: FE will derive distinct storage sizes from existing list endpoint

    

    
}
