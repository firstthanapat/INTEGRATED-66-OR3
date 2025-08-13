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
import sit.int221.backend.dtos.SaleItemDetailForCreateOrUpdateDto;
import sit.int221.backend.entities.Brand;
import sit.int221.backend.entities.Saleitem;
import sit.int221.backend.entities.SaleitemImage;
import sit.int221.backend.exceptions.ItemNotFoundException;
import sit.int221.backend.exceptions.SaleItemCreateException;
import sit.int221.backend.repositories.BrandRepository;
import sit.int221.backend.repositories.SaleitemRepository;
import sit.int221.backend.repositories.SaleitemImageRepository;
import org.springframework.web.multipart.MultipartFile;
import java.util.ArrayList;
import java.util.Set;
import java.util.HashSet;
import sit.int221.backend.dtos.ImageDisplayDTO;
import java.util.UUID;
import sit.int221.backend.dtos.SaleItemWithImageInfo;
import sit.int221.backend.dtos.SaleItemImageRequest;

@Service
public class SaleitemService {
    @Autowired
    private SaleitemRepository saleitemRepository;
    @Autowired
    private BrandRepository brandRepository;
    @Autowired
    private SaleitemImageRepository saleitemImageRepository;
    @Autowired
    private ModelMapper modelMapper;

 
    @Autowired
    private GoogleCloudStorageService googleCloudStorageService;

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
            List<String> filterStorageSizes) {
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
                    new Sort.Order(Sort.Direction.ASC, "id"));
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
                pageable);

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

    public SaleItemDetailDTO getSaleItemDetailById(Integer id) {
        Saleitem saleitem = getSaleItemById(id);
        SaleItemDetailDTO dto = modelMapper.map(saleitem, SaleItemDetailDTO.class);

        // Set brand name
        dto.setBrandName(saleitem.getBrand().getName());

        // Map images to saleItemImages
        if (saleitem.getImages() != null && !saleitem.getImages().isEmpty()) {
            List<ImageDisplayDTO> imageDTOs = saleitem.getImages().stream()
                    .filter(img -> img.getFileName() != null)
                    .map(img -> new ImageDisplayDTO(
                            img.getFileName(),
                            img.getSortOrder() != null ? img.getSortOrder() : 1))
                    .collect(Collectors.toList());
            dto.setSaleItemImages(imageDTOs);
        }

        return dto;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public SaleItemDetailDTO createSaleItemV2(SaleItemDetailForCreateOrUpdateDto request, List<MultipartFile> images) {
        try {
            // Validate required fields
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

            Brand brand = brandRepository.findById(request.getBrand().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Brand not found"));

            // Create Saleitem entity
            Saleitem saleitem = new Saleitem();
            saleitem.setModel(request.getModel());
            saleitem.setDescription(request.getDescription());
            saleitem.setPrice(request.getPrice());
            saleitem.setRamGb(request.getRamGb());
            saleitem.setScreenSizeInch(
                    request.getScreenSizeInch() != null ? BigDecimal.valueOf(request.getScreenSizeInch()) : null);
            saleitem.setQuantity(request.getQuantity() != null ? request.getQuantity() : 1);
            saleitem.setStorageGb(request.getStorageGb());
            saleitem.setColor(request.getColor());
            saleitem.setBrand(brand);
            saleitem.setCreatedOn(Instant.now());
            saleitem.setUpdatedOn(Instant.now());

            // Save saleitem first
            Saleitem savedSaleitem = saleitemRepository.save(saleitem);

            // Handle images if provided
            if (images != null && !images.isEmpty()) {
                List<SaleitemImage> saleitemImages = new ArrayList<>();
                for (int i = 0; i < images.size(); i++) {
                    MultipartFile image = images.get(i);
                    if (image != null && !image.isEmpty()) {
                        SaleitemImage saleitemImage = new SaleitemImage();
                        saleitemImage.setSaleitem(savedSaleitem);
                        
                        // สร้างชื่อไฟล์ตาม pattern: {saleitemId}-{order}.{extension}
                        String extension = "";
                        if (image.getOriginalFilename() != null && image.getOriginalFilename().contains(".")) {
                            extension = image.getOriginalFilename().substring(image.getOriginalFilename().lastIndexOf('.'));
                        }
                        String customFileName = savedSaleitem.getId() + "-" + (i + 1) + extension;
                        saleitemImage.setFileName(customFileName);
                        
                        saleitemImage.setSortOrder(i + 1);
                        saleitemImage.setStatus("new"); // เซ็ต status เป็น "new"
                        saleitemImage.setCreatedOn(Instant.now());
                        saleitemImage.setUpdatedOn(Instant.now());

                        // เพิ่ม field ที่จำเป็นตาม entity และอัพโหลดไปยัง GCS
                        saleitemImage.setFileSize(image.getSize());
                        saleitemImage.setMimeType(image.getContentType());
                        try {
                            String folder = "saleitems/" + savedSaleitem.getId();
                            String publicUrl = googleCloudStorageService.uploadFileWithCustomName(image, folder, customFileName);
                            String imageKey = folder + "/" + customFileName;

                            saleitemImage.setImageUrl(publicUrl);
                            saleitemImage.setImageKey(imageKey);
                        } catch (Exception ex) {
                            throw new SaleItemCreateException("Failed to upload image: " + image.getOriginalFilename());
                        }
                        saleitemImage.setIsPrimary(i == 0); // รูปแรกเป็น primary

                        saleitemImages.add(saleitemImage);
                    }
                }
                if (!saleitemImages.isEmpty()) {
                    saleitemImageRepository.saveAll(saleitemImages);
                    savedSaleitem.setImages(saleitemImages);
                }
            }

            // Return DTO with the same structure as GET endpoint
            return getSaleItemDetailById(savedSaleitem.getId());
        } catch (SaleItemCreateException e) {
            throw e;
        } catch (Exception e) {
            throw new SaleItemCreateException("Failed to create sale item: " + e.getMessage());
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void deleteSaleItemV2(Integer id) {
        Saleitem saleitem = getSaleItemById(id);
    
        // ลบไฟล์รูปออกจาก GCS ก่อน (ถ้ามี key)
        if (saleitem.getImages() != null && !saleitem.getImages().isEmpty()) {
            for (SaleitemImage image : saleitem.getImages()) {
                String key = image.getImageKey();
                if (key != null && !key.isBlank()) {
                    try {
                        googleCloudStorageService.deleteFile(key);
                    } catch (Exception e) {
                        System.err.println("Failed to delete image from GCS: " + key);
                    }
                }
            }
        }
    
        // ลบข้อมูลรูปใน DB แล้วค่อยลบ sale item
        saleitemImageRepository.deleteBySaleitemId(id);
        saleitemRepository.delete(saleitem);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
public SaleItemDetailDTO updateSaleItemImagesV2(Integer id, List<MultipartFile> images) {
    try {
        Saleitem existingSaleitem = getSaleItemById(id);
        
        // ลบรูปภาพเก่าทั้งหมด
        if (existingSaleitem.getImages() != null && !existingSaleitem.getImages().isEmpty()) {
            for (SaleitemImage oldImage : existingSaleitem.getImages()) {
                if (oldImage.getImageKey() != null) {
                    try {
                        // ลบรูปจาก Google Cloud Storage
                        googleCloudStorageService.deleteFile(oldImage.getImageKey());
                    } catch (Exception e) {
                        System.err.println("Failed to delete old image from storage: " + oldImage.getImageKey());
                    }
                }
            }
            // ลบข้อมูลรูปภาพเก่าจาก database
            saleitemImageRepository.deleteBySaleitemId(id);
        }
        
        // อัพโหลดรูปภาพใหม่
        List<SaleitemImage> newImages = new ArrayList<>();
        if (images != null && !images.isEmpty()) {
            for (int i = 0; i < images.size(); i++) {
                MultipartFile image = images.get(i);
                if (image != null && !image.isEmpty()) {
                    try {
                        // สร้าง SaleitemImage entity ใหม่ และอัพโหลดขึ้น GCS
                        SaleitemImage saleitemImage = new SaleitemImage();
                        saleitemImage.setSaleitem(existingSaleitem);
                        
                        // สร้างชื่อไฟล์ตาม pattern: {saleitemId}-{order}.{extension}
                        String extension = "";
                        if (image.getOriginalFilename() != null && image.getOriginalFilename().contains(".")) {
                            extension = image.getOriginalFilename().substring(image.getOriginalFilename().lastIndexOf('.'));
                        }
                        String customFileName = existingSaleitem.getId() + "-" + (i + 1) + extension;
                        saleitemImage.setFileName(customFileName);
                        
                        // Upload to GCS
                        try {
                            String folder = "saleitems/" + existingSaleitem.getId();
                            String publicUrl = googleCloudStorageService.uploadFileWithCustomName(image, folder, customFileName);
                            String imageKey = folder + "/" + customFileName;
                            saleitemImage.setImageUrl(publicUrl);
                            saleitemImage.setImageKey(imageKey);
                        } catch (Exception ex) {
                            throw new RuntimeException("Failed to upload image to storage", ex);
                        }
                        saleitemImage.setFileSize(image.getSize());
                        saleitemImage.setMimeType(image.getContentType());
                        saleitemImage.setSortOrder(i + 1);
                        saleitemImage.setStatus("new"); // เซ็ต status เป็น "new"
                        saleitemImage.setIsPrimary(i == 0);
                        saleitemImage.setCreatedOn(Instant.now());
                        saleitemImage.setUpdatedOn(Instant.now());
                        
                        newImages.add(saleitemImage);
                    } catch (Exception e) {
                        System.err.println("Error creating SaleitemImage: " + e.getMessage());
                        e.printStackTrace();
                        throw e;
                    }
                }
            }
        }
        
        // บันทึกรูปภาพใหม่ลง database
        if (!newImages.isEmpty()) {
            existingSaleitem.setImages(newImages);
            saleitemRepository.save(existingSaleitem);
        }
        
        // อัพเดท timestamp
        existingSaleitem.setUpdatedOn(Instant.now());
        saleitemRepository.save(existingSaleitem);
        
        // Convert to DTO และ return
        SaleItemDetailDTO responseDTO = modelMapper.map(existingSaleitem, SaleItemDetailDTO.class);
        responseDTO.setBrandName(existingSaleitem.getBrand().getName());
        
        // Map รูปภาพใหม่
        if (!newImages.isEmpty()) {
            List<ImageDisplayDTO> imageDTOs = newImages.stream()
                .filter(img -> img.getFileName() != null)
                .map(img -> new ImageDisplayDTO(
                    img.getFileName(), 
                    img.getSortOrder() != null ? img.getSortOrder() : 1
                ))
                .collect(Collectors.toList());
            responseDTO.setSaleItemImages(imageDTOs);
        }
        
        return responseDTO;
        
    } catch (Exception e) {
        System.err.println("Error in updateSaleItemImagesV2: " + e.getMessage());
        e.printStackTrace();
        throw e;
    }
}

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public SaleItemDetailDTO updateSaleItemV2(Integer id, SaleItemWithImageInfo request) {
        try {
            // หา sale item ที่มีอยู่
            Saleitem existingSaleitem = getSaleItemById(id);
            
            // อัพเดทข้อมูล sale item ถ้ามี
            if (request.getSaleItem() != null) {
                SaleItemDetailForCreateOrUpdateDto saleItemData = request.getSaleItem();
                
                // Validate required fields
                if (saleItemData.getModel() != null && saleItemData.getModel().trim().isEmpty()) {
                    throw new SaleItemCreateException("Model cannot be empty");
                }
                if (saleItemData.getDescription() != null && saleItemData.getDescription().trim().isEmpty()) {
                    throw new SaleItemCreateException("Description cannot be empty");
                }
                if (saleItemData.getPrice() != null && saleItemData.getPrice() < 0) {
                    throw new SaleItemCreateException("Price must be >= 0");
                }
                
                // อัพเดทข้อมูล
                if (saleItemData.getModel() != null) {
                    existingSaleitem.setModel(saleItemData.getModel().trim());
                }
                if (saleItemData.getDescription() != null) {
                    existingSaleitem.setDescription(saleItemData.getDescription().trim());
                }
                if (saleItemData.getPrice() != null) {
                    existingSaleitem.setPrice(saleItemData.getPrice());
                }
                if (saleItemData.getRamGb() != null) {
                    existingSaleitem.setRamGb(saleItemData.getRamGb());
                }
                if (saleItemData.getScreenSizeInch() != null) {
                    existingSaleitem.setScreenSizeInch(BigDecimal.valueOf(saleItemData.getScreenSizeInch()));
                }
                if (saleItemData.getQuantity() != null) {
                    existingSaleitem.setQuantity(saleItemData.getQuantity());
                }
                if (saleItemData.getStorageGb() != null) {
                    existingSaleitem.setStorageGb(saleItemData.getStorageGb());
                }
                if (saleItemData.getColor() != null) {
                    existingSaleitem.setColor(saleItemData.getColor().trim());
                }
                
                // อัพเดท brand ถ้ามี
                if (saleItemData.getBrand() != null && saleItemData.getBrand().getId() != null) {
                    Brand brand = brandRepository.findById(saleItemData.getBrand().getId())
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Brand not found"));
                    existingSaleitem.setBrand(brand);
                }
                
                existingSaleitem.setUpdatedOn(Instant.now());
            }
            
            // จัดการรูปภาพถ้ามี
            if (request.getImageInfos() != null && !request.getImageInfos().isEmpty()) {
                List<SaleitemImage> updatedImages = new ArrayList<>();
                Set<String> onlineFileNames = new HashSet<>();
                
                // รวบรวมรูปที่มี status "ONLINE" ก่อน
                for (SaleItemImageRequest imageInfo : request.getImageInfos()) {
                    if ("ONLINE".equals(imageInfo.getStatus())) {
                        onlineFileNames.add(imageInfo.getFileName());
                    }
                }
                
                // ลบรูปที่ไม่ได้อยู่ในรายการ "ONLINE" ออกจาก GCS
                List<SaleitemImage> existingImages = saleitemImageRepository.findBySaleitemIdOrderBySortOrderAsc(id);
                for (SaleitemImage existingImage : existingImages) {
                    if (!onlineFileNames.contains(existingImage.getFileName())) {
                        // ลบรูปจาก GCS
                        if (existingImage.getImageKey() != null) {
                            try {
                                googleCloudStorageService.deleteFile(existingImage.getImageKey());
                            } catch (Exception e) {
                                System.err.println("Failed to delete image from GCS: " + existingImage.getImageKey());
                            }
                        }
                    }
                }
                
                // ประมวลผลรูปภาพตาม request
                for (SaleItemImageRequest imageInfo : request.getImageInfos()) {
                    if ("ONLINE".equals(imageInfo.getStatus())) {
                        // รูปที่มีอยู่แล้ว - หาและเพิ่มกลับเข้าไป
                        SaleitemImage existingImage = saleitemImageRepository.findBySaleitemIdAndFileName(id, imageInfo.getFileName())
                                .orElse(null);
                        if (existingImage != null) {
                            existingImage.setSortOrder(imageInfo.getOrder());
                            existingImage.setUpdatedOn(Instant.now());
                            updatedImages.add(existingImage);
                        }
                    } else if ("NEW".equals(imageInfo.getStatus()) && imageInfo.getImageFile() != null) {
                        // รูปใหม่ - อัพโหลดและสร้างใหม่
                        MultipartFile imageFile = imageInfo.getImageFile();
                        if (!imageFile.isEmpty()) {
                            SaleitemImage newImage = new SaleitemImage();
                            newImage.setSaleitem(existingSaleitem);
                            
                            // สร้างชื่อไฟล์ตาม pattern: {saleitemId}-{order}.{extension}
                            String extension = "";
                            if (imageFile.getOriginalFilename() != null && imageFile.getOriginalFilename().contains(".")) {
                                extension = imageFile.getOriginalFilename().substring(imageFile.getOriginalFilename().lastIndexOf('.'));
                            }
                            String customFileName = existingSaleitem.getId() + "-" + imageInfo.getOrder() + extension;
                            newImage.setFileName(customFileName);
                            
                            newImage.setSortOrder(imageInfo.getOrder());
                            newImage.setStatus("new");
                            newImage.setFileSize(imageFile.getSize());
                            newImage.setMimeType(imageFile.getContentType());
                            newImage.setCreatedOn(Instant.now());
                            newImage.setUpdatedOn(Instant.now());
                            
                            // อัพโหลดไปยัง GCS
                            try {
                                String folder = "saleitems/" + existingSaleitem.getId();
                                String publicUrl = googleCloudStorageService.uploadFileWithCustomName(imageFile, folder, customFileName);
                                String imageKey = folder + "/" + customFileName;
                                newImage.setImageUrl(publicUrl);
                                newImage.setImageKey(imageKey);
                            } catch (Exception ex) {
                                throw new RuntimeException("Failed to upload image: " + imageFile.getOriginalFilename(), ex);
                            }
                            
                            updatedImages.add(newImage);
                        }
                    }
                }
                
                // ลบรูปภาพเก่าทั้งหมดจาก database
                saleitemImageRepository.deleteBySaleitemId(id);
                
                // บันทึกรูปภาพใหม่
                if (!updatedImages.isEmpty()) {
                    saleitemImageRepository.saveAll(updatedImages);
                    existingSaleitem.setImages(updatedImages);
                }
            }
            
            // บันทึก sale item
            Saleitem savedSaleitem = saleitemRepository.save(existingSaleitem);
            
            // Return DTO
            return getSaleItemDetailById(savedSaleitem.getId());
            
        } catch (SaleItemCreateException e) {
            throw e;
        } catch (Exception e) {
            throw new SaleItemCreateException("Failed to update sale item: " + e.getMessage());
        }
    }

private String generateUniqueFileName(String originalFileName) {
    String extension = "";
    if (originalFileName != null && originalFileName.contains(".")) {
        extension = originalFileName.substring(originalFileName.lastIndexOf('.'));
    }
    return UUID.randomUUID().toString() + extension;
}
}
