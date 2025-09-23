
package sit.int221.backend.services;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.HashMap;
import com.fasterxml.jackson.databind.ObjectMapper;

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
import sit.int221.backend.specifications.SaleitemSpecification;
import org.springframework.web.multipart.MultipartFile;
import java.util.ArrayList;

import sit.int221.backend.dtos.ImageDisplayDTO;
import sit.int221.backend.dtos.SaleItemWithImageInfo;
import sit.int221.backend.dtos.SaleItemImageRequest;
import sit.int221.backend.dtos.SaleItemImagesUpdateRequest;
import sit.int221.backend.dtos.ImageUpdateRequest;
import sit.int221.backend.dtos.SaleItemResponse;
import sit.int221.backend.dtos.SaleItemImageResponse;
import org.springframework.data.jpa.domain.Specification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import sit.int221.backend.exceptions.ImageUpdateException;
import sit.int221.backend.exceptions.ImageNotFoundException;
import sit.int221.backend.utils.JwtUtil;
import sit.int221.backend.entities.User;
import sit.int221.backend.repositories.UserRepository;
import io.jsonwebtoken.Claims;
import sit.int221.backend.exceptions.TooManyImagesException;
import sit.int221.backend.dtos.SaleItemSellerDTO;
import sit.int221.backend.dtos.SellerDTO;

@Service
public class SaleitemService {
    private static final Logger logger = LoggerFactory.getLogger(SaleitemService.class);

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
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserRepository userRepository;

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
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Brand not found"));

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
            Integer filterPriceLower,
            Integer filterPriceUpper,
            List<String> filterStorages,
            String searchKeyWord) {
        
        logger.debug("getSaleItemsV2 called with: page={}, size={}, sortField={}, sortDirection={}, filterBrands={}, filterPriceLower={}, filterPriceUpper={}, filterStorages={}, searchKeyWord='{}'", 
            page, size, sortField, sortDirection, filterBrands, filterPriceLower, filterPriceUpper, filterStorages, searchKeyWord);
        
        try {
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

            // Create specification for filtering and searching
            Specification<Saleitem> spec = SaleitemSpecification.withFilters(
                    searchKeyWord,
                    filterBrands,
                    filterPriceLower,
                    filterPriceUpper,
                    filterStorages);

            logger.debug("Executing repository query with specification");
            Page<Saleitem> result = saleitemRepository.findAll(spec, pageable);
            logger.debug("Query completed. Found {} items, total pages: {}", result.getContent().size(), result.getTotalPages());

            List<SaleItemDetailDTO> content = result.getContent().stream()
                    .map(item -> {
                        SaleItemDetailDTO dto = modelMapper.map(item, SaleItemDetailDTO.class);
                        dto.setBrandName(item.getBrand().getName());
                        
                        // Map images to saleItemImages
                        List<ImageDisplayDTO> imageDTOs = (item.getImages() != null && !item.getImages().isEmpty())
                            ? item.getImages().stream()
                                .filter(img -> img.getFileName() != null)
                                .sorted((img1, img2) -> {
                                    Integer order1 = img1.getImageViewOrder() != null ? img1.getImageViewOrder() : 1;
                                    Integer order2 = img2.getImageViewOrder() != null ? img2.getImageViewOrder() : 1;
                                    return order1.compareTo(order2);
                                })
                                .map(img -> new ImageDisplayDTO(
                                    img.getFileName(),
                                    img.getImageViewOrder() != null ? img.getImageViewOrder() : 1,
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
            
            logger.debug("Response built successfully with {} items", content.size());
            return response;
            
        } catch (Exception e) {
            logger.error("Error in getSaleItemsV2: {}", e.getMessage(), e);
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, 
                "Failed to fetch sale items: " + e.getMessage());
        }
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
                Integer order1 = img1.getImageViewOrder() != null ? img1.getImageViewOrder() : 1;
                Integer order2 = img2.getImageViewOrder() != null ? img2.getImageViewOrder() : 1;
                return order1.compareTo(order2);
            })
            .map(img -> new ImageDisplayDTO(
                img.getFileName(),
                img.getImageViewOrder() != null ? img.getImageViewOrder() : 1,
                img.getImageUrl()))
            .collect(Collectors.toList())
        : new java.util.ArrayList<>();
    dto.setSaleItemImages(imageDTOs);

    return dto;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public SaleItemDetailDTO createSaleItemV2(SaleItemDetailForCreateOrUpdateDto request, List<MultipartFile> images, String accessToken) {
        try {
            // Validate token and get seller ID
            Claims claims = jwtUtil.validateToken(accessToken);
            if (!jwtUtil.isAccessToken(accessToken)) {
                throw new RuntimeException("Invalid token type: access token required");
            }
            Integer sellerId = claims.get("id", Integer.class);
            String userRole = claims.get("role", String.class);
            
            // Check if user is SELLER
            if (!"SELLER".equals(userRole)) {
                throw new RuntimeException("Forbidden: Only SELLER users can create sale items");
            }
            
            // Check if user is active
            User user = userRepository.findById(sellerId).orElseThrow(() -> new RuntimeException("Unauthorized: Seller not found"));
            if (user.getIsActive() == null || !user.getIsActive()) {
                throw new RuntimeException("Forbidden: User is not active");
            }
            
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
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Brand not found"));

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
            saleitem.setSeller(user); // Set the seller from the authenticated user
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
                        
                        saleitemImage.setImageViewOrder(i + 1);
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
    public SaleItemSellerDTO createSaleItemForSeller(Integer sellerId, SaleItemDetailForCreateOrUpdateDto request, List<MultipartFile> images, String accessToken) {
        try {
            // Validate token and get seller ID from token
            Claims claims = jwtUtil.validateToken(accessToken);
            if (!jwtUtil.isAccessToken(accessToken)) {
                throw new RuntimeException("Invalid token type: access token required");
            }
            Integer tokenSellerId = claims.get("id", Integer.class);
            String userRole = claims.get("role", String.class);
            
            // Check if user is SELLER
            if (!"SELLER".equals(userRole)) {
                throw new RuntimeException("Forbidden: Only SELLER users can create sale items");
            }
            
            // Check if seller ID in path matches the ID in token
            if (!sellerId.equals(tokenSellerId)) {
                throw new RuntimeException("Forbidden: Seller ID in path does not match token");
            }
            
            // Check if user is active
            User user = userRepository.findById(sellerId).orElseThrow(() -> new RuntimeException("Unauthorized: Seller not found"));
            if (user.getIsActive() == null || !user.getIsActive()) {
                throw new RuntimeException("Forbidden: User is not active");
            }
            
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
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Brand not found"));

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
            saleitem.setSeller(user); // Set the seller from the authenticated user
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
                        
                        saleitemImage.setImageViewOrder(i + 1);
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

            // Convert images to ImageDisplayDTO
            List<ImageDisplayDTO> imageDTOs = new ArrayList<>();
            if (savedSaleitem.getImages() != null && !savedSaleitem.getImages().isEmpty()) {
                for (SaleitemImage image : savedSaleitem.getImages()) {
                    ImageDisplayDTO imageDTO = new ImageDisplayDTO(
                        image.getFileName(),
                        image.getImageViewOrder(),
                        image.getImageUrl()
                    );
                    imageDTOs.add(imageDTO);
                }
            }

            // Return SaleItemSellerDTO
            return new SaleItemSellerDTO(
                savedSaleitem.getId(),
                savedSaleitem.getModel(),
                savedSaleitem.getBrand().getName(),
                savedSaleitem.getDescription(),
                savedSaleitem.getPrice(),
                savedSaleitem.getRamGb(),
                savedSaleitem.getScreenSizeInch() != null ? savedSaleitem.getScreenSizeInch().doubleValue() : null,
                savedSaleitem.getQuantity(),
                savedSaleitem.getStorageGb(),
                savedSaleitem.getColor(),
                new SellerDTO(savedSaleitem.getSeller().getId().longValue(), savedSaleitem.getSeller().getNickName()),
                imageDTOs,
                savedSaleitem.getCreatedOn(),
                savedSaleitem.getUpdatedOn()
            );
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
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Brand not found"));
                    existingSaleitem.setBrand(brand);
                }
                existingSaleitem.setUpdatedOn(Instant.now());
            } else {
                System.out.println("[updateSaleItemV2] request.getSaleItem() == null");
            }

            // --- จัดการรูปภาพตาม status ---
            List<SaleitemImage> existingImages = saleitemImageRepository.findBySaleitemIdOrderByImageViewOrderAsc(id);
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
                            if (order != null && !order.equals(img.getImageViewOrder())) {
                                img.setImageViewOrder(order);
                            }
                            imagesToSave.add(img);
                            existingImageMap.remove(fileName);
                        }
                    } else if ("MOVE".equals(status)) {
                        SaleitemImage img = existingImageMap.get(fileName);
                        if (img != null) {
                            if (order != null && !order.equals(img.getImageViewOrder())) {
                                img.setImageViewOrder(order);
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
                            newImage.setImageViewOrder(order);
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
                            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Brand not found"));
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
                    saleitemImage.setImageViewOrder(i + 1);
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

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public SaleItemResponse updateSaleItemAndImages(Integer saleItemId, String saleItemDataJson, String imagesJson, List<MultipartFile> uploadFiles) {
        try {
            // 1) Update sale item data if provided
            if (saleItemDataJson != null && !saleItemDataJson.trim().isEmpty()) {
                updateSaleItemData(saleItemId, saleItemDataJson);
            }
            
            // 2) Update images if provided
            if (imagesJson != null && !imagesJson.trim().isEmpty()) {
                return updateSaleItemImages(saleItemId, parseImageRequest(imagesJson), uploadFiles);
            } else {
                // If no image update, just return current state
                List<SaleitemImage> currentImages = saleitemImageRepository.findBySaleitemIdOrderByImageViewOrderAsc(saleItemId);
                return buildResponse(saleItemId, currentImages);
            }
            
        } catch (Exception e) {
            logger.error("Error updating sale item and images: {}", e.getMessage(), e);
            throw new ImageUpdateException("Failed to update sale item and images: " + e.getMessage(), e);
        }
    }
    
    private void updateSaleItemData(Integer saleItemId, String saleItemDataJson) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            SaleItemDetailForCreateOrUpdateDto saleItemData = objectMapper.readValue(saleItemDataJson, SaleItemDetailForCreateOrUpdateDto.class);
            
            Saleitem existingSaleitem = getSaleItemById(saleItemId);
            
            // Validate and update fields
            if (saleItemData.getModel() != null) {
                if (saleItemData.getModel().trim().isEmpty()) {
                    throw new SaleItemCreateException("Model cannot be empty");
                }
                existingSaleitem.setModel(saleItemData.getModel().trim());
            }
            
            if (saleItemData.getDescription() != null) {
                if (saleItemData.getDescription().trim().isEmpty()) {
                    throw new SaleItemCreateException("Description cannot be empty");
                }
                existingSaleitem.setDescription(saleItemData.getDescription().trim());
            }
            
            if (saleItemData.getPrice() != null) {
                if (saleItemData.getPrice() < 0) {
                    throw new SaleItemCreateException("Price must be >= 0");
                }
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
            
            // Update brand if provided
            if (saleItemData.getBrand() != null && saleItemData.getBrand().getId() != null) {
                Brand brand = brandRepository.findById(saleItemData.getBrand().getId())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Brand not found"));
                existingSaleitem.setBrand(brand);
            }
            
            existingSaleitem.setUpdatedOn(Instant.now());
            saleitemRepository.save(existingSaleitem);
            
        } catch (SaleItemCreateException e) {
            throw e;
        } catch (Exception e) {
            throw new SaleItemCreateException("Failed to update sale item data: " + e.getMessage());
        }
    }
    
    private SaleItemImagesUpdateRequest parseImageRequest(String imagesJson) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            List<ImageUpdateRequest> imageRequests = objectMapper.readValue(imagesJson, 
                objectMapper.getTypeFactory().constructCollectionType(List.class, ImageUpdateRequest.class));
            
            SaleItemImagesUpdateRequest request = new SaleItemImagesUpdateRequest();
            request.setImages(imageRequests);
            return request;
        } catch (Exception e) {
            throw new ImageUpdateException("Failed to parse image request: " + e.getMessage());
        }
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public SaleItemResponse updateSaleItemImages(Integer saleItemId, SaleItemImagesUpdateRequest request, List<MultipartFile> uploadFiles) {
        try {
            // Validate request
            validateRequest(request, uploadFiles);
            
            // Load current images
            List<SaleitemImage> currentImages = saleitemImageRepository.findBySaleitemIdOrderByImageViewOrderAsc(saleItemId);
            
            int indexUpload = 0;
            
            // 1) DELETE
            currentImages = applyDeletes(currentImages, request);
            
            // 2) REPLACE
            currentImages = applyReplacements(currentImages, request, uploadFiles, indexUpload);
            
            // 3) ADD
            currentImages = applyAdds(currentImages, request, uploadFiles, indexUpload, saleItemId);
            
            // 4) APPLY REORDER
            applyReorderFromRequest(currentImages, request);
            
            // 5) NORMALIZE ORDER
            normalizeOrder(currentImages);
            
            // 6) SAVE & RETURN
            saleitemImageRepository.saveAll(currentImages);
            saleitemImageRepository.flush();
            
            return buildResponse(saleItemId, currentImages);
            
        } catch (Exception e) {
            logger.error("Error updating sale item images: {}", e.getMessage(), e);
            throw new ImageUpdateException("Failed to update images: " + e.getMessage(), e);
        }
    }
    
    private void validateRequest(SaleItemImagesUpdateRequest request, List<MultipartFile> uploadFiles) {
        if (request == null || request.getImages() == null) {
            throw new ImageUpdateException("Request and images list cannot be null");
        }
        
        int addCount = 0;
        int replaceCount = 0;
        
        for (ImageUpdateRequest img : request.getImages()) {
            if ("add".equals(img.getAction())) {
                addCount++;
            } else if ("replace".equals(img.getAction())) {
                replaceCount++;
            }
        }
        
        int requiredFiles = addCount + replaceCount;
        if (uploadFiles == null || uploadFiles.size() < requiredFiles) {
            throw new ImageUpdateException("Insufficient upload files. Required: " + requiredFiles + ", Provided: " + (uploadFiles != null ? uploadFiles.size() : 0));
        }
        
        // Validate that all upload files are images
        if (uploadFiles != null) {
            for (MultipartFile file : uploadFiles) {
                if (file != null && !file.isEmpty()) {
                    validateImageFile(file);
                }
            }
        }
    }
    
    private void validateImageFile(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new ImageUpdateException("Invalid file type. Only image files are allowed. Received: " + contentType);
        }
        
        // Check for specific image formats
        String[] allowedTypes = {
            "image/jpeg", "image/jpg", "image/png", "image/gif", 
            "image/webp", "image/bmp", "image/tiff", "image/svg+xml"
        };
        
        boolean isValidType = false;
        for (String allowedType : allowedTypes) {
            if (allowedType.equals(contentType)) {
                isValidType = true;
                break;
            }
        }
        
        if (!isValidType) {
            throw new ImageUpdateException("Unsupported image format. Allowed formats: JPEG, JPG, PNG, GIF, WebP, BMP, TIFF, SVG. Received: " + contentType);
        }
        
        // Check file size (optional - you can adjust the limit)
        long maxSize = 10 * 1024 * 1024; // 10MB
        if (file.getSize() > maxSize) {
            throw new ImageUpdateException("File size too large. Maximum size allowed: 10MB. Received: " + (file.getSize() / 1024 / 1024) + "MB");
        }
    }
    
    private List<SaleitemImage> applyDeletes(List<SaleitemImage> currentImages, SaleItemImagesUpdateRequest request) {
        List<SaleitemImage> toRemove = new ArrayList<>();
        
        for (ImageUpdateRequest imgRequest : request.getImages()) {
            if ("delete".equals(imgRequest.getAction())) {
                SaleitemImage imageToDelete = findImageByBaseName(currentImages, imgRequest.getFileName());
                if (imageToDelete == null) {
                    throw new ImageNotFoundException("Image not found: " + imgRequest.getFileName());
                }
                
                // Delete from GCS
                googleCloudStorageService.deleteFromGcs(imageToDelete.getSaleitem().getId(), imageToDelete.getFileName());
                
                // Delete from database
                saleitemImageRepository.delete(imageToDelete);
                
                toRemove.add(imageToDelete);
            }
        }
        
        currentImages.removeAll(toRemove);
        return currentImages;
    }
    
    private List<SaleitemImage> applyReplacements(List<SaleitemImage> currentImages, SaleItemImagesUpdateRequest request, 
                                                 List<MultipartFile> uploadFiles, int indexUpload) {
        for (ImageUpdateRequest imgRequest : request.getImages()) {
            if ("replace".equals(imgRequest.getAction())) {
                SaleitemImage imageToReplace = findImageByBaseName(currentImages, imgRequest.getFileName());
                if (imageToReplace == null) {
                    throw new ImageNotFoundException("Image not found: " + imgRequest.getFileName());
                }
                
                // Find the correct file using uploadKey
                MultipartFile newFile = null;
                if (imgRequest.getUploadKey() != null) {
                    // Map uploadKey to file index: "file1" = 0, "file2" = 1, etc.
                    String key = imgRequest.getUploadKey();
                    if (key.startsWith("file")) {
                        try {
                            int fileIndex = Integer.parseInt(key.substring(4)) - 1; // "file1" -> 0, "file2" -> 1
                            if (fileIndex >= 0 && fileIndex < uploadFiles.size()) {
                                newFile = uploadFiles.get(fileIndex);
                            }
                        } catch (NumberFormatException e) {
                            // Ignore and use indexUpload as fallback
                        }
                    }
                }
                
                // Fallback to indexUpload if uploadKey mapping failed
                if (newFile == null) {
                    if (indexUpload >= uploadFiles.size()) {
                        throw new ImageUpdateException("Insufficient upload files for replacement");
                    }
                    newFile = uploadFiles.get(indexUpload++);
                }
                
                // Delete old file from GCS
                googleCloudStorageService.deleteFromGcs(imageToReplace.getSaleitem().getId(), imageToReplace.getFileName());
                
                try {
                    // Generate new filename with saleitemid-order format
                    String extension = getFileExtension(newFile.getOriginalFilename());
                    String newFileName = imageToReplace.getSaleitem().getId() + "-" + imageToReplace.getImageViewOrder() + extension;
                    
                    // Upload new file with custom filename
                    String uploadedFileName = googleCloudStorageService.uploadFileWithCustomName(newFile, 
                        "saleitems/" + imageToReplace.getSaleitem().getId(), newFileName);
                    String newUrl = googleCloudStorageService.generatePublicUrl(imageToReplace.getSaleitem().getId(), newFileName);
                    
                    // Update image record
                    imageToReplace.setFileName(newFileName);
                    imageToReplace.setImageUrl(newUrl);
                    imageToReplace.setImageKey("saleitems/" + imageToReplace.getSaleitem().getId() + "/" + newFileName);
                    imageToReplace.setFileSize(newFile.getSize());
                    imageToReplace.setMimeType(newFile.getContentType());
                    imageToReplace.setUpdatedOn(Instant.now());
                    
                } catch (Exception e) {
                    throw new ImageUpdateException("Failed to replace image: " + e.getMessage(), e);
                }
            }
        }
        
        return currentImages;
    }
    
    private List<SaleitemImage> applyAdds(List<SaleitemImage> currentImages, SaleItemImagesUpdateRequest request, 
                                         List<MultipartFile> uploadFiles, int indexUpload, Integer saleItemId) {
        Saleitem saleitem = getSaleItemById(saleItemId);
        
        for (ImageUpdateRequest imgRequest : request.getImages()) {
            if ("add".equals(imgRequest.getAction())) {
                // Find the correct file using uploadKey
                MultipartFile newFile = null;
                if (imgRequest.getUploadKey() != null) {
                    // Map uploadKey to file index: "file1" = 0, "file2" = 1, etc.
                    String key = imgRequest.getUploadKey();
                    if (key.startsWith("file")) {
                        try {
                            int fileIndex = Integer.parseInt(key.substring(4)) - 1; // "file1" -> 0, "file2" -> 1
                            if (fileIndex >= 0 && fileIndex < uploadFiles.size()) {
                                newFile = uploadFiles.get(fileIndex);
                            }
                        } catch (NumberFormatException e) {
                            // Ignore and use indexUpload as fallback
                        }
                    }
                }
                
                // Fallback to indexUpload if uploadKey mapping failed
                if (newFile == null) {
                    if (indexUpload >= uploadFiles.size()) {
                        throw new ImageUpdateException("Insufficient upload files for addition");
                    }
                    newFile = uploadFiles.get(indexUpload++);
                }
                
                try {
                    // Generate new filename with saleitemid-order format
                    String extension = getFileExtension(newFile.getOriginalFilename());
                    String newFileName = saleitem.getId() + "-" + (imgRequest.getImageViewOrder() != null ? imgRequest.getImageViewOrder() : 1) + extension;
                    
                    // Upload new file with custom filename
                    String uploadedFileName = googleCloudStorageService.uploadFileWithCustomName(newFile, 
                        "saleitems/" + saleitem.getId(), newFileName);
                    String newUrl = googleCloudStorageService.generatePublicUrl(saleitem.getId(), newFileName);
                    
                    // Create new image record
                    SaleitemImage newImage = new SaleitemImage();
                    newImage.setSaleitem(saleitem);
                    newImage.setFileName(newFileName);
                    newImage.setImageUrl(newUrl);
                    newImage.setImageKey("saleitems/" + saleitem.getId() + "/" + newFileName);
                    newImage.setFileSize(newFile.getSize());
                    newImage.setMimeType(newFile.getContentType());
                    newImage.setImageViewOrder(imgRequest.getImageViewOrder() != null ? imgRequest.getImageViewOrder() : 1);
                    newImage.setIsPrimary(false);
                    newImage.setStatus("new");
                    newImage.setCreatedOn(Instant.now());
                    newImage.setUpdatedOn(Instant.now());
                    
                    currentImages.add(newImage);
                    
                } catch (Exception e) {
                    throw new ImageUpdateException("Failed to add image: " + e.getMessage(), e);
                }
            }
        }
        
        return currentImages;
    }
    
    private void applyReorderFromRequest(List<SaleitemImage> currentImages, SaleItemImagesUpdateRequest request) {
        for (ImageUpdateRequest imgRequest : request.getImages()) {
            if ("keep".equals(imgRequest.getAction()) || "replace".equals(imgRequest.getAction())) {
                SaleitemImage image = findImageByBaseName(currentImages, imgRequest.getFileName());
                
                if (image != null && imgRequest.getImageViewOrder() != null) {
                    image.setImageViewOrder(imgRequest.getImageViewOrder());
                }
            }
        }
    }
    
    private void normalizeOrder(List<SaleitemImage> currentImages) {
        // Sort by current imageViewOrder
        currentImages.sort((img1, img2) -> {
            Integer order1 = img1.getImageViewOrder() != null ? img1.getImageViewOrder() : 1;
            Integer order2 = img2.getImageViewOrder() != null ? img2.getImageViewOrder() : 1;
            return order1.compareTo(order2);
        });
        
        // Check if total images exceed limit
        if (currentImages.size() > 4) {
            throw new TooManyImagesException("Maximum 4 images allowed. Current count: " + currentImages.size());
        }
        
        // Create a mapping of current filenames to their target filenames
        Map<String, String> renameMapping = new HashMap<>();
        for (int i = 0; i < currentImages.size(); i++) {
            SaleitemImage image = currentImages.get(i);
            Integer newOrder = i + 1;
            
            // Update order
            image.setImageViewOrder(newOrder);
            
            // Check if filename needs to be updated
            String extension = getFileExtension(image.getFileName());
            String expectedFileName = image.getSaleitem().getId() + "-" + newOrder + extension;
            String currentFileName = image.getFileName();
            
            // Add to mapping if filename needs to change
            if (!expectedFileName.equals(currentFileName)) {
                renameMapping.put(currentFileName, expectedFileName);
            }
        }
        
        // If we have files to rename, use a more robust approach
        if (!renameMapping.isEmpty()) {
            // Step 1: Rename all files to unique temporary names
            Map<String, String> tempMapping = new HashMap<>();
            long timestamp = System.currentTimeMillis();
            
            for (Map.Entry<String, String> entry : renameMapping.entrySet()) {
                String currentFileName = entry.getKey();
                String targetFileName = entry.getValue();
                String extension = getFileExtension(currentFileName);
                String tempFileName = "temp_" + timestamp + "_" + tempMapping.size() + extension;
                
                try {
                    // Rename to temp
                    googleCloudStorageService.renameFile(
                        currentImages.get(0).getSaleitem().getId(), 
                        currentFileName, 
                        tempFileName
                    );
                    
                    tempMapping.put(tempFileName, targetFileName);
                    
                    // Update the image object temporarily
                    SaleitemImage image = currentImages.stream()
                        .filter(img -> img.getFileName().equals(currentFileName))
                        .findFirst()
                        .orElse(null);
                    if (image != null) {
                        image.setFileName(tempFileName);
                        image.setImageKey("saleitems/" + image.getSaleitem().getId() + "/" + tempFileName);
                        image.setImageUrl(googleCloudStorageService.generatePublicUrl(image.getSaleitem().getId(), tempFileName));
                    }
                    
                } catch (Exception e) {
                    throw new ImageUpdateException("Failed to rename to temp: " + currentFileName + " to " + tempFileName + " - " + e.getMessage(), e);
                }
            }
            
            // Step 2: Rename from temp to final names
            for (Map.Entry<String, String> entry : tempMapping.entrySet()) {
                String tempFileName = entry.getKey();
                String finalFileName = entry.getValue();
                
                try {
                    // Rename to final
                    googleCloudStorageService.renameFile(
                        currentImages.get(0).getSaleitem().getId(), 
                        tempFileName, 
                        finalFileName
                    );
                    
                    // Update the image object
                    SaleitemImage image = currentImages.stream()
                        .filter(img -> img.getFileName().equals(tempFileName))
                        .findFirst()
                        .orElse(null);
                    if (image != null) {
                        image.setFileName(finalFileName);
                        image.setImageKey("saleitems/" + image.getSaleitem().getId() + "/" + finalFileName);
                        image.setImageUrl(googleCloudStorageService.generatePublicUrl(image.getSaleitem().getId(), finalFileName));
                        image.setUpdatedOn(Instant.now());
                    }
                    
                } catch (Exception e) {
                    throw new ImageUpdateException("Failed to rename from temp to final: " + tempFileName + " to " + finalFileName + " - " + e.getMessage(), e);
                }
            }
        }
    }
    
    private SaleItemResponse buildResponse(Integer saleItemId, List<SaleitemImage> currentImages) {
        Saleitem saleitem = getSaleItemById(saleItemId);
        SaleItemResponse response = new SaleItemResponse();
        
        // Map basic fields
        response.setId(saleitem.getId());
        response.setModel(saleitem.getModel());
        response.setBrandName(saleitem.getBrand().getName());
        response.setDescription(saleitem.getDescription());
        response.setPrice(saleitem.getPrice());
        response.setRamGb(saleitem.getRamGb());
        response.setScreenSizeInch(saleitem.getScreenSizeInch() != null ? saleitem.getScreenSizeInch().doubleValue() : null);
        response.setQuantity(saleitem.getQuantity());
        response.setStorageGb(saleitem.getStorageGb());
        response.setColor(saleitem.getColor());
        response.setCreatedOn(saleitem.getCreatedOn());
        response.setUpdatedOn(saleitem.getUpdatedOn());
        
        // Map images from currentImages (already processed)
        List<SaleItemImageResponse> imageResponses = currentImages.stream()
            .map(this::mapToImageResponse)
            .collect(Collectors.toList());
        response.setImages(imageResponses);
        
        return response;
    }
    
    private SaleItemImageResponse mapToImageResponse(SaleitemImage image) {
        SaleItemImageResponse response = new SaleItemImageResponse();
        response.setId(image.getId());
        response.setFileName(image.getFileName());
        response.setImageUrl(image.getImageUrl());
        response.setImageKey(image.getImageKey());
        response.setFileSize(image.getFileSize());
        response.setMimeType(image.getMimeType());
        response.setIsPrimary(image.getIsPrimary());
        response.setImageViewOrder(image.getImageViewOrder());
        response.setStatus(image.getStatus());
        response.setCreatedOn(image.getCreatedOn());
        response.setUpdatedOn(image.getUpdatedOn());
        return response;
    }
    
    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf("."));
    }
    
    private SaleitemImage findImageByBaseName(List<SaleitemImage> images, String baseName) {
        // Remove extension from baseName for comparison
        final String baseNameWithoutExt;
        if (baseName.contains(".")) {
            baseNameWithoutExt = baseName.substring(0, baseName.lastIndexOf("."));
        } else {
            baseNameWithoutExt = baseName;
        }
        
        return images.stream()
            .filter(img -> {
                String imgBaseName = img.getFileName();
                if (imgBaseName.contains(".")) {
                    imgBaseName = imgBaseName.substring(0, imgBaseName.lastIndexOf("."));
                }
                return imgBaseName.equals(baseNameWithoutExt);
            })
            .findFirst()
            .orElse(null);
    }
    
    public Object getSaleItemsBySellerId(Integer sellerId, String accessToken, int page, int size, String sortField, String sortDirection) {
        // Validate token and ensure id in token matches requested id
        Claims claims = jwtUtil.validateToken(accessToken);
        if (!jwtUtil.isAccessToken(accessToken)) {
            throw new RuntimeException("Invalid token type: access token required");
        }
        Integer tokenUserId = claims.get("id", Integer.class);
        if (tokenUserId == null || !tokenUserId.equals(sellerId)) {
            throw new RuntimeException("Forbidden: request seller id not matched with id in access token");
        }
        // Check if user is active
        User user = userRepository.findById(sellerId).orElseThrow(() -> new RuntimeException("Unauthorized: Seller not found"));
        if (user.getIsActive() == null || !user.getIsActive()) {
            throw new RuntimeException("Forbidden: User is not active");
        }
        // Sorting
        Sort sort;
        if (sortField != null && !sortField.equals("id")) {
            sort = Sort.by(
                new Sort.Order(Sort.Direction.fromString(sortDirection), sortField),
                new Sort.Order(Sort.Direction.ASC, "id")
            );
        } else {
            sort = Sort.by(new Sort.Order(Sort.Direction.fromString(sortDirection), "id"));
        }
        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Saleitem> result = saleitemRepository.findAll((root, query, cb) -> cb.equal(root.get("seller").get("id"), sellerId), pageable);
        List<SaleItemSellerDTO> content = result.getContent().stream().map(item -> {
            // Convert images to ImageDisplayDTO
            List<ImageDisplayDTO> imageDTOs = new ArrayList<>();
            if (item.getImages() != null && !item.getImages().isEmpty()) {
                for (SaleitemImage image : item.getImages()) {
                    ImageDisplayDTO imageDTO = new ImageDisplayDTO(
                        image.getFileName(),
                        image.getImageViewOrder(),
                        image.getImageUrl()
                    );
                    imageDTOs.add(imageDTO);
                }
            }
            
            return new SaleItemSellerDTO(
                item.getId(),
                item.getModel(),
                item.getBrand().getName(),
                item.getDescription(),
                item.getPrice(),
                item.getRamGb(),
                item.getScreenSizeInch() != null ? item.getScreenSizeInch().doubleValue() : null,
                item.getQuantity(),
                item.getStorageGb(),
                item.getColor(),
                new SellerDTO(item.getSeller().getId().longValue(), item.getSeller().getNickName()),
                imageDTOs,
                item.getCreatedOn(),
                item.getUpdatedOn()
            );
        }).collect(Collectors.toList());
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
}
