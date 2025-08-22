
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

import sit.int221.backend.dtos.ImageDisplayDTO;
import sit.int221.backend.dtos.SaleItemWithImageInfo;
import sit.int221.backend.dtos.SaleItemImageRequest;
import sit.int221.backend.specifications.SaleItemSpecification;
import org.springframework.data.jpa.domain.Specification;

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
            List<String> filterStorageSizes,
            String searchKeyword) {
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

        // Use native query for search, specification for other filters
        if (searchKeyword != null && !searchKeyword.trim().isEmpty()) {
            System.out.println("Using native search query for keyword: " + searchKeyword);
            result = saleitemRepository.findBySearchKeyword(searchKeyword.trim(), pageable);
        } else {
            // Use specification for other filters
            Specification<Saleitem> spec = Specification.where(null);
            
            try {
                // Add brand filter specification
                if (filterBrands != null && !filterBrands.isEmpty()) {
                    System.out.println("Adding brand filters: " + filterBrands);
                    spec = spec.and(SaleItemSpecification.withBrands(filterBrands));
                }
                
                // Add price range filter specification
                if (filterMinPrice != null || filterMaxPrice != null) {
                    System.out.println("Adding price range: " + filterMinPrice + " - " + filterMaxPrice);
                    spec = spec.and(SaleItemSpecification.withPriceRange(filterMinPrice, filterMaxPrice));
                }
                
                // Add storage size filter specification
                if (filterStorageSizes != null && !filterStorageSizes.isEmpty()) {
                    System.out.println("Adding storage filters: " + filterStorageSizes);
                    spec = spec.and(SaleItemSpecification.withStorageSizes(filterStorageSizes));
                }

                System.out.println("Executing specification query...");
                result = saleitemRepository.findAll(spec, pageable);
                System.out.println("Query executed successfully. Found " + result.getTotalElements() + " items.");
            } catch (Exception e) {
                System.err.println("Error in specification query: " + e.getMessage());
                e.printStackTrace();
                throw e;
            }
        }

        List<SaleItemDetailDTO> content = result.getContent().stream()
                .map(item -> {
                    SaleItemDetailDTO dto = modelMapper.map(item, SaleItemDetailDTO.class);
                    dto.setBrandName(item.getBrand().getName());
                    
                    // Map images to saleItemImages
                    List<ImageDisplayDTO> imageDTOs = (item.getImages() != null && !item.getImages().isEmpty())
                        ? item.getImages().stream()
                            .filter(img -> img.getFileName() != null)
                            .sorted((img1, img2) -> {
                                Integer order1 = img1.getSortOrder() != null ? img1.getSortOrder() : 1;
                                Integer order2 = img2.getSortOrder() != null ? img2.getSortOrder() : 1;
                                return order1.compareTo(order2);
                            })
                            .map(img -> new ImageDisplayDTO(
                                img.getFileName(),
                                img.getSortOrder() != null ? img.getSortOrder() : 1,
                                img.getImageUrl()))
                            .collect(Collectors.toList())
                        : new java.util.ArrayList<>();
                    dto.setSaleItemImages(imageDTOs);
                    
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

    // Map images to saleItemImages (always set, even if empty)
    List<ImageDisplayDTO> imageDTOs = (saleitem.getImages() != null && !saleitem.getImages().isEmpty())
        ? saleitem.getImages().stream()
            .filter(img -> img.getFileName() != null)
            .sorted((img1, img2) -> {
                Integer order1 = img1.getSortOrder() != null ? img1.getSortOrder() : 1;
                Integer order2 = img2.getSortOrder() != null ? img2.getSortOrder() : 1;
                return order1.compareTo(order2);
            })
            .map(img -> new ImageDisplayDTO(
                img.getFileName(),
                img.getSortOrder() != null ? img.getSortOrder() : 1,
                img.getImageUrl()))
            .collect(Collectors.toList())
        : new java.util.ArrayList<>();
    dto.setSaleItemImages(imageDTOs);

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
    
        // ลบโฟลเดอร์รูปทั้งหมดออกจาก GCS
        String folderPath = "saleitems/" + id;
        try {
            googleCloudStorageService.deleteFolder(folderPath);
        } catch (Exception e) {
            System.err.println("Failed to delete folder from GCS: " + folderPath + ", error: " + e.getMessage());
        }
    
        // ลบข้อมูลรูปใน DB แล้วค่อยลบ sale item
        saleitemImageRepository.deleteBySaleitemId(id);
        saleitemRepository.delete(saleitem);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public SaleItemDetailDTO updateSaleItemV2(Integer id, SaleItemWithImageInfo request, List<org.springframework.web.multipart.MultipartFile> images) {
        // Log imageInfos ที่ status = NEW และ log error ถ้า imageFile เป็น null หรือ empty
        if (request.getImageInfos() != null) {
            for (SaleItemImageRequest imageInfo : request.getImageInfos()) {
                if ("NEW".equals(imageInfo.getStatus())) {
                    if (imageInfo.getImageFile() == null || imageInfo.getImageFile().isEmpty()) {
                        System.err.println("[updateSaleItemV2][ERROR] imageFile is null or empty for fileName=" + imageInfo.getFileName());
                    } else {
                        System.out.println("[updateSaleItemV2] Uploading new image: " + imageInfo.getFileName() + ", size=" + imageInfo.getImageFile().getSize());
                    }
                }
            }
        }
        // Log imageInfos ที่ status = NEW แต่ไม่ได้ map imageFile
        if (request.getImageInfos() != null) {
            for (SaleItemImageRequest imageInfo : request.getImageInfos()) {
                if ("NEW".equals(imageInfo.getStatus()) && imageInfo.getImageFile() == null) {
                    System.err.println("[updateSaleItemV2][WARNING] imageInfo status=NEW but imageFile is null: fileName=" + imageInfo.getFileName());
                }
            }
        }
        // Map MultipartFile จาก images ไปยัง imageInfos (จับคู่ด้วย fileName)
        if (request.getImageInfos() != null && images != null) {
            for (SaleItemImageRequest imageInfo : request.getImageInfos()) {
                if ("NEW".equals(imageInfo.getStatus()) && imageInfo.getFileName() != null) {
                    for (org.springframework.web.multipart.MultipartFile file : images) {
                        if (file.getOriginalFilename() != null && file.getOriginalFilename().equals(imageInfo.getFileName())) {
                            imageInfo.setImageFile(file);
                            break;
                        }
                    }
                }
            }
        }
        try {
            System.out.println("[updateSaleItemV2] id=" + id);
            System.out.println("[updateSaleItemV2] request=" + request);
            // หา sale item ที่มีอยู่
            Saleitem existingSaleitem = getSaleItemById(id);
            System.out.println("[updateSaleItemV2] found saleitem: " + existingSaleitem);

            // อัพเดทข้อมูล sale item ถ้ามี
            if (request.getSaleItem() != null) {
                SaleItemDetailForCreateOrUpdateDto saleItemData = request.getSaleItem();
                System.out.println("[updateSaleItemV2] saleItemData=" + saleItemData);
                // Validate required fields
                System.out.println("[updateSaleItemV2] model=" + saleItemData.getModel());
                System.out.println("[updateSaleItemV2] description=" + saleItemData.getDescription());
                System.out.println("[updateSaleItemV2] price=" + saleItemData.getPrice());
                if (saleItemData.getModel() != null && saleItemData.getModel().trim().isEmpty()) {
                    System.out.println("[updateSaleItemV2] Model is empty");
                    throw new SaleItemCreateException("Model cannot be empty");
                }
                if (saleItemData.getDescription() != null && saleItemData.getDescription().trim().isEmpty()) {
                    System.out.println("[updateSaleItemV2] Description is empty");
                    throw new SaleItemCreateException("Description cannot be empty");
                }
                if (saleItemData.getPrice() != null && saleItemData.getPrice() < 0) {
                    System.out.println("[updateSaleItemV2] Price < 0");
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
                    System.out.println("[updateSaleItemV2] brandId=" + saleItemData.getBrand().getId());
                    Brand brand = brandRepository.findById(saleItemData.getBrand().getId())
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Brand not found"));
                    existingSaleitem.setBrand(brand);
                }
                existingSaleitem.setUpdatedOn(Instant.now());
            } else {
                System.out.println("[updateSaleItemV2] request.getSaleItem() == null");
            }

            // --- จัดการรูปภาพตาม status ---
            List<SaleitemImage> existingImages = saleitemImageRepository.findBySaleitemIdOrderBySortOrderAsc(id);
            java.util.Map<String, SaleitemImage> existingImageMap = existingImages.stream()
                .collect(java.util.stream.Collectors.toMap(SaleitemImage::getFileName, img -> img));

            List<SaleitemImage> imagesToSave = new java.util.ArrayList<>();
            List<SaleitemImage> imagesToDelete = new java.util.ArrayList<>();

            if (request.getImageInfos() != null) {
                System.out.println("[updateSaleItemV2] imageInfos size=" + request.getImageInfos().size());
                for (SaleItemImageRequest imageInfo : request.getImageInfos()) {
                    System.out.println("[updateSaleItemV2] imageInfo=" + imageInfo);
                    String status = imageInfo.getStatus();
                    String fileName = imageInfo.getFileName();
                    Integer order = imageInfo.getOrder();
                    System.out.println("[updateSaleItemV2] status=" + status + ", fileName=" + fileName + ", order=" + order);

                    if ("ONLINE".equals(status)) {
                        SaleitemImage img = existingImageMap.get(fileName);
                        if (img != null) {
                            if (order != null && !order.equals(img.getSortOrder())) {
                                img.setSortOrder(order);
                            }
                            imagesToSave.add(img);
                            existingImageMap.remove(fileName);
                        }
                    } else if ("MOVE".equals(status)) {
                        SaleitemImage img = existingImageMap.get(fileName);
                        if (img != null) {
                            if (order != null && !order.equals(img.getSortOrder())) {
                                img.setSortOrder(order);
                            }
                            imagesToSave.add(img);
                            existingImageMap.remove(fileName);
                        }
                    } else if ("DELETE".equals(status)) {
                        SaleitemImage img = existingImageMap.get(fileName);
                        if (img != null) {
                            imagesToDelete.add(img);
                            existingImageMap.remove(fileName);
                        }
                    } else if ("NEW".equals(status)) {
                        MultipartFile imageFile = imageInfo.getImageFile();
                        System.out.println("[DEBUG][NEW] fileName=" + fileName + ", order=" + order);
                        if (imageFile != null) {
                            System.out.println("[DEBUG][NEW] imageFile originalName=" + imageFile.getOriginalFilename() + ", size=" + imageFile.getSize());
                        } else {
                            System.out.println("[DEBUG][NEW] imageFile is null");
                        }
                        // ถ้ามี fileName ซ้ำกับของเดิม ให้ overwrite ไฟล์ใน GCS ก่อน แล้วค่อยลบ DB รูปเก่า
                        SaleitemImage oldImage = existingImageMap.get(fileName);
                        String folder = "saleitems/" + existingSaleitem.getId();
                        String extension = "";
                        if (imageFile != null && imageFile.getOriginalFilename() != null && imageFile.getOriginalFilename().contains(".")) {
                            extension = imageFile.getOriginalFilename().substring(imageFile.getOriginalFilename().lastIndexOf('.'));
                        }
                        String customFileName = existingSaleitem.getId() + "-" + order + extension;
                        String imageKey = folder + "/" + customFileName;
                        if (imageFile != null && !imageFile.isEmpty()) {
                            System.out.println("[updateSaleItemV2] Start uploading file (overwrite if exists): " + imageFile.getOriginalFilename());
                            SaleitemImage newImage = new SaleitemImage();
                            newImage.setSaleitem(existingSaleitem);
                            newImage.setFileName(customFileName);
                            newImage.setSortOrder(order);
                            newImage.setStatus("NEW");
                            newImage.setFileSize(imageFile.getSize());
                            newImage.setMimeType(imageFile.getContentType());
                            newImage.setCreatedOn(Instant.now());
                            newImage.setUpdatedOn(Instant.now());

                            String publicUrl = null;
                            try {
                                publicUrl = googleCloudStorageService.uploadFileWithCustomName(imageFile, folder, customFileName);
                                newImage.setImageUrl(publicUrl);
                                newImage.setImageKey(imageKey);
                                System.out.println("[updateSaleItemV2] Uploaded file: " + customFileName + " to " + publicUrl);
                            } catch (Exception ex) {
                                System.err.println("[updateSaleItemV2][ERROR] Failed to upload file to GCS: " + ex.getMessage());
                                ex.printStackTrace();
                                throw new SaleItemCreateException("Failed to upload image to GCS: " + imageFile.getOriginalFilename());
                            }
                            imagesToSave.add(newImage);
                        } else {
                            System.err.println("[updateSaleItemV2][ERROR] imageFile is null or empty for fileName=" + fileName);
                        }
                        // หลังจากอัปโหลดไฟล์ใหม่แล้ว ค่อยลบ DB รูปเก่า (ไม่ต้องลบไฟล์ใน GCS เพราะ overwrite ทับชื่อเดิม)
                        if (oldImage != null) {
                            System.out.println("[DEBUG][NEW] Found old image to replace: " + oldImage.getFileName() + ", key=" + oldImage.getImageKey());
                            imagesToDelete.add(oldImage);
                            existingImageMap.remove(fileName);
                        } else {
                            System.out.println("[DEBUG][NEW] No old image to replace for fileName=" + fileName);
                        }
                    }
                }
            } else {
                System.out.println("[updateSaleItemV2] request.getImageInfos() == null");
            }

            for (SaleitemImage img : existingImageMap.values()) {
                imagesToDelete.add(img);
            }

            // รวบรวม imageKey ของไฟล์ใหม่ที่เพิ่ง upload (เพื่อกันลบไฟล์ใหม่)
            java.util.Set<String> newImageKeys = new java.util.HashSet<>();
            for (SaleitemImage img : imagesToSave) {
                if (img.getImageKey() != null) {
                    newImageKeys.add(img.getImageKey());
                }
            }
            for (SaleitemImage img : imagesToDelete) {
                if (img.getImageKey() != null && !newImageKeys.contains(img.getImageKey())) {
                    try {
                        googleCloudStorageService.deleteFile(img.getImageKey());
                    } catch (Exception e) {
                        System.out.println("[updateSaleItemV2] Failed to delete image from GCS: " + img.getImageKey());
                    }
                }
                saleitemImageRepository.delete(img);
            }

            saleitemImageRepository.saveAll(imagesToSave);
            if (existingSaleitem.getImages() != null) {
                existingSaleitem.getImages().clear();
                if (!imagesToSave.isEmpty()) {
                    existingSaleitem.getImages().addAll(imagesToSave);
                }
            }

            Saleitem savedSaleitem = saleitemRepository.save(existingSaleitem);
            System.out.println("[updateSaleItemV2] updated saleitem id=" + savedSaleitem.getId());
            return getSaleItemDetailById(savedSaleitem.getId());
        } catch (SaleItemCreateException e) {
            System.out.println("[updateSaleItemV2] SaleItemCreateException: " + e.getMessage());
            e.printStackTrace();
            throw e;
        } catch (Exception e) {
            System.out.println("[updateSaleItemV2] Exception: " + e.getMessage());
            e.printStackTrace();
            throw new SaleItemCreateException("Failed to update sale item: " + e.getMessage());
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public SaleItemDetailDTO updateSaleItemImagesReplaceV2(Integer id,
            SaleItemDetailForCreateOrUpdateDto saleItemData,
            List<MultipartFile> images) {
        try {
            // Find existing sale item
            Saleitem existingSaleitem = getSaleItemById(id);

            // Optional: update basic sale item fields if provided
            if (saleItemData != null) {
                if (saleItemData.getModel() != null && saleItemData.getModel().trim().isEmpty()) {
                    throw new SaleItemCreateException("Model cannot be empty");
                }
                if (saleItemData.getDescription() != null && saleItemData.getDescription().trim().isEmpty()) {
                    throw new SaleItemCreateException("Description cannot be empty");
                }
                if (saleItemData.getPrice() != null && saleItemData.getPrice() < 0) {
                    throw new SaleItemCreateException("Price must be >= 0");
                }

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
                    existingSaleitem.setScreenSizeInch(java.math.BigDecimal.valueOf(saleItemData.getScreenSizeInch()));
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
                if (saleItemData.getBrand() != null && saleItemData.getBrand().getId() != null) {
                    Brand brand = brandRepository.findById(saleItemData.getBrand().getId())
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Brand not found"));
                    existingSaleitem.setBrand(brand);
                }
                existingSaleitem.setUpdatedOn(Instant.now());
            }

            // Delete all existing images from GCS folder
            String folderPath = "saleitems/" + id;
            try {
                googleCloudStorageService.deleteFolder(folderPath);
            } catch (Exception ex) {
                System.out.println("[updateSaleItemImagesReplaceV2] Failed to delete folder from GCS: " + folderPath + ", error: " + ex.getMessage());
            }
            // Clear managed collection so orphanRemoval deletes rows on save
            if (existingSaleitem.getImages() != null) {
                existingSaleitem.getImages().clear();
            }

            // Upload new images in order if provided
            List<SaleitemImage> imagesToSave = new ArrayList<>();
            if (images != null && !images.isEmpty()) {
                String folder = "saleitems/" + existingSaleitem.getId();
                for (int i = 0; i < images.size(); i++) {
                    MultipartFile image = images.get(i);
                    if (image == null || image.isEmpty()) {
                        continue;
                    }
                    SaleitemImage saleitemImage = new SaleitemImage();
                    saleitemImage.setSaleitem(existingSaleitem);

                    String extension = "";
                    if (image.getOriginalFilename() != null && image.getOriginalFilename().contains(".")) {
                        extension = image.getOriginalFilename().substring(image.getOriginalFilename().lastIndexOf('.'));
                    }
                    String customFileName = existingSaleitem.getId() + "-" + (i + 1) + extension;
                    saleitemImage.setFileName(customFileName);
                    saleitemImage.setSortOrder(i + 1);
                    saleitemImage.setStatus("new");
                    saleitemImage.setCreatedOn(Instant.now());
                    saleitemImage.setUpdatedOn(Instant.now());
                    saleitemImage.setFileSize(image.getSize());
                    saleitemImage.setMimeType(image.getContentType());

                    try {
                        String publicUrl = googleCloudStorageService.uploadFileWithCustomName(image, folder, customFileName);
                        String imageKey = folder + "/" + customFileName;
                        saleitemImage.setImageUrl(publicUrl);
                        saleitemImage.setImageKey(imageKey);
                    } catch (Exception ex) {
                        throw new SaleItemCreateException("Failed to upload image: " + image.getOriginalFilename());
                    }

                    saleitemImage.setIsPrimary(i == 0);
                    imagesToSave.add(saleitemImage);
                    // Add to managed collection instead of replacing reference
                    existingSaleitem.getImages().add(saleitemImage);
                }
            }

            Saleitem saved = saleitemRepository.save(existingSaleitem);
            return getSaleItemDetailById(saved.getId());
        } catch (ItemNotFoundException e) {
            throw e;
        } catch (SaleItemCreateException e) {
            throw e;
        } catch (Exception e) {
            throw new SaleItemCreateException("Failed to update sale item: " + e.getMessage());
        }
    }
}
