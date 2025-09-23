package sit.int221.backend.controllers;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.MediaType;

import sit.int221.backend.dtos.SaleItemDetailDTO;
import sit.int221.backend.dtos.SaleitemDTO;
import sit.int221.backend.dtos.SaleitemRequestDTO;
import sit.int221.backend.dtos.SaleItemDetailForCreateOrUpdateDto;
import sit.int221.backend.dtos.SaleItemImagesUpdateRequest;
import sit.int221.backend.dtos.SaleItemResponse;
import sit.int221.backend.dtos.SaleItemSellerDTO;
import sit.int221.backend.entities.Saleitem;
import sit.int221.backend.exceptions.ItemNotFoundException;
import sit.int221.backend.exceptions.SaleItemCreateException;
import sit.int221.backend.exceptions.ImageUpdateException;
import sit.int221.backend.exceptions.ImageNotFoundException;
import sit.int221.backend.exceptions.TooManyImagesException;
import sit.int221.backend.services.SaleitemService;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestPart;
import com.fasterxml.jackson.databind.ObjectMapper;
import sit.int221.backend.dtos.ImageUpdateRequest;

@CrossOrigin(origins = "*", allowedHeaders = "*")
@RestController
@RequestMapping("/itb-mshop")
public class SaleitemController {
    @Autowired
    private SaleitemService saleitemService;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private sit.int221.backend.repositories.SaleitemImageRepository saleitemImageRepository;

    @Autowired
    private sit.int221.backend.services.GoogleCloudStorageService googleCloudStorageService;

    @GetMapping("/v1/sale-items")
    public List<SaleitemDTO> getAllSaleitem() {
        return saleitemService.getAllSaleitem().stream()
                .map(item -> modelMapper.map(item, SaleitemDTO.class))
                .toList();
    }

    // Proxy download for a specific sale item image to avoid CORS issues when FE needs the original file
    @GetMapping(value = "/v2/sale-items/{id}/images/{fileName}")
    public ResponseEntity<byte[]> downloadSaleItemImage(
            @PathVariable Integer id,
            @PathVariable String fileName) {
        try {
            var imageOpt = saleitemImageRepository.findBySaleitemIdAndFileName(id, fileName);
            if (imageOpt.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Image not found");
            }
            var image = imageOpt.get();
            byte[] bytes = googleCloudStorageService.downloadFile(image.getImageKey());
            MediaType contentType = MediaType.APPLICATION_OCTET_STREAM;
            if (image.getMimeType() != null) {
                try {
                    contentType = MediaType.parseMediaType(image.getMimeType());
                } catch (Exception ignore) {}
            }
            return ResponseEntity.ok()
                    .contentType(contentType)
                    .body(bytes);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to download image");
        }
    }

    // get sale item by id
    @GetMapping("/v1/sale-items/{id}")
    public SaleItemDetailDTO getSaleItemById(@PathVariable Integer id) {
        Saleitem saleitem = saleitemService.getSaleItemById(id);
        return modelMapper.map(saleitem, SaleItemDetailDTO.class);
    }

    @GetMapping("/v1/sale-items/list")
    public List<SaleItemDetailDTO> getAllSaleitemList() {
        return saleitemService.getAllSaleitem().stream()
                .map(item -> modelMapper.map(item, SaleItemDetailDTO.class))
                .toList();
    }

    @PostMapping("/v1/sale-items")
    public ResponseEntity<SaleItemDetailDTO> createSaleItem(@RequestBody SaleitemRequestDTO saleitemRequestDTO) {
        Saleitem savedSaleitem = saleitemService.createSaleItem(saleitemRequestDTO);
        SaleItemDetailDTO responseDTO = modelMapper.map(savedSaleitem, SaleItemDetailDTO.class);
        return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
    }

    @PutMapping("/v1/sale-items/{id}")
    public ResponseEntity<SaleItemDetailDTO> updateSaleItem(@PathVariable Integer id,
            @RequestBody SaleitemRequestDTO saleitemRequestDTO) {
        try {
            Saleitem updatedSaleitem = saleitemService.updateSaleItem(id, saleitemRequestDTO);
            return ResponseEntity.ok(modelMapper.map(updatedSaleitem, SaleItemDetailDTO.class)); // 200
        } catch (ItemNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage()); // 404
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Sale item update failed"); // 500
        }
    }

    @DeleteMapping("/v1/sale-items/{id}")
    public ResponseEntity<Void> deleteSaleItem(@PathVariable Integer id) {
        try {
            saleitemService.deleteSaleItemById(id);
            return ResponseEntity.noContent().build();
        } catch (ItemNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Sale item does not exist");
        }
    }

    @GetMapping("/v2/sale-items")
    public ResponseEntity<?> getSaleItemsV2(
            @RequestParam(required = true) Integer page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdOn") String sortField,
            @RequestParam(defaultValue = "asc") String sortDirection,
            @RequestParam(required = false) List<String> filterBrands,
            @RequestParam(required = false) Integer filterPriceLower,
            @RequestParam(required = false) Integer filterPriceUpper,
            @RequestParam(required = false) List<String> filterStorages,
            @RequestParam(required = false) String searchKeyWord) {
        try {
            var result = saleitemService.getSaleItemsV2(page, size, sortField, sortDirection, filterBrands,
                    filterPriceLower, filterPriceUpper, filterStorages, searchKeyWord);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to fetch sale items");
        }
    }

    // get sale item by id
    @GetMapping("/v2/sale-items/{id}")
    public ResponseEntity<SaleItemDetailDTO> getSaleItemByIdV2(@PathVariable Integer id) {
        try {
            SaleItemDetailDTO responseDTO = saleitemService.getSaleItemDetailById(id);
            return ResponseEntity.ok()
                    .header("Content-Type", "application/hal+json")
                    .body(responseDTO);
        } catch (ItemNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Sale item not found");
        }
    }

    // create sale item and image
    @PostMapping("/v2/sale-items")
    public ResponseEntity<SaleItemDetailDTO> createSaleItemV2(
            @ModelAttribute SaleItemDetailForCreateOrUpdateDto newSaleItem,
            @RequestParam(required = false) List<MultipartFile> images,
            @RequestHeader("Authorization") String authorization) {
        try {
            String token = authorization.replace("Bearer ", "");
            SaleItemDetailDTO responseDTO = saleitemService.createSaleItemV2(newSaleItem, images, token);
            return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("Forbidden")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
            } else if (e.getMessage().contains("Unauthorized")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
            }
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Sale item create failed");
        }
    }

    // create sale item for specific seller
    @PostMapping("/v2/sellers/{id}/sale-items")
    public ResponseEntity<SaleItemSellerDTO> createSaleItemForSeller(
            @PathVariable Integer id,
            @ModelAttribute SaleItemDetailForCreateOrUpdateDto newSaleItem,
            @RequestParam(required = false) List<MultipartFile> images,
            @RequestHeader("Authorization") String authorization) {
        try {
            String token = authorization.replace("Bearer ", "");
            SaleItemSellerDTO responseDTO = saleitemService.createSaleItemForSeller(id, newSaleItem, images, token);
            return new ResponseEntity<>(responseDTO, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("Forbidden")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(null);
            } else if (e.getMessage().contains("Unauthorized")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
            }
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Sale item create failed");
        }
    }

    // delete sale item and image
    @DeleteMapping("/v2/sale-items/{id}")
    public ResponseEntity<Void> deleteSaleItemV2(@PathVariable Integer id) {
        try {
            saleitemService.deleteSaleItemV2(id);
            return ResponseEntity.noContent().build(); // 204
        } catch (ItemNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Sale item does not exist"); // 404
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Sale item deletion failed");
        }
    }

    // delete single image of sale item and remove file from GCS

    // update sale item and image
    
    
    // Updated endpoint for sale item and image management
    @PutMapping(value = "/v2/sale-items/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SaleItemResponse> updateSaleItemAndImages(
            @PathVariable Integer id,
            @RequestPart(value = "saleItemData", required = false) String saleItemDataJson,
            @RequestPart(value = "images", required = false) String imagesJson,
            @RequestPart(value = "uploadFiles", required = false) List<MultipartFile> uploadFiles) {
        try {
            SaleItemResponse response = saleitemService.updateSaleItemAndImages(id, saleItemDataJson, imagesJson, uploadFiles);
            return ResponseEntity.ok(response);
        } catch (ItemNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Sale item not found");
        } catch (ImageUpdateException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (ImageNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (TooManyImagesException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (SaleItemCreateException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            System.err.println("[updateSaleItemAndImages][ERROR] " + e.getClass().getSimpleName() + ": " + e.getMessage());
            e.printStackTrace();
            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                e.getMessage() != null ? e.getMessage() : "Update failed"
            );
        }
    }

    @GetMapping("/v2/sellers/{id}/sale-items")
    public ResponseEntity<?> getSaleItemsBySellerId(
            @PathVariable Integer id,
            @RequestHeader("Authorization") String authorization,
            @RequestParam(required = true) Integer page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdOn") String sortField,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        try {
            String token = authorization.replace("Bearer ", "");
            Object response = saleitemService.getSaleItemsBySellerId(id, token, page, size, sortField, sortDirection);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("Forbidden")) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                    new sit.int221.backend.dtos.AuthenticationErrorResponse(403, "Forbidden", e.getMessage(), "/itb-mshop/v2/sellers/" + id + "/sale-items")
                );
            } else if (e.getMessage().contains("Unauthorized")
                    || e.getMessage().contains("Invalid JWT token")
                    || e.getMessage().contains("Invalid token")) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                    new sit.int221.backend.dtos.AuthenticationErrorResponse(401, "Unauthorized", e.getMessage(), "/itb-mshop/v2/sellers/" + id + "/sale-items")
                );
            } else {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    new sit.int221.backend.dtos.AuthenticationErrorResponse(400, "Bad Request", e.getMessage(), "/itb-mshop/v2/sellers/" + id + "/sale-items")
                );
            }
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to fetch seller's sale items");
        }
    }

}
