package sit.int221.backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import sit.int221.backend.dtos.ImageUploadResponse;
import sit.int221.backend.dtos.ImageUpdateRequest;
import sit.int221.backend.entities.SaleitemImage;
import sit.int221.backend.services.SaleitemImageService;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/itb-mshop")
@CrossOrigin(origins = "*")
public class SaleitemImageController {

    @Autowired
    private SaleitemImageService saleitemImageService;

    @GetMapping("/images/{saleitemId}")
    public ResponseEntity<List<SaleitemImage>> getImages(@PathVariable Integer saleitemId) {
        try {
            System.out.println("GET /images/" + saleitemId + " - Fetching images");
            List<SaleitemImage> images = saleitemImageService.getImagesBySaleitemId(saleitemId);
            System.out.println("Found " + images.size() + " images for saleitem " + saleitemId);
            for (SaleitemImage img : images) {
                System.out.println("Image ID: " + img.getId() + ", URL: " + img.getImageUrl() + ", Primary: " + img.getIsPrimary());
            }
            return ResponseEntity.ok(images);
        } catch (Exception e) {
            System.err.println("Error fetching images for saleitem " + saleitemId + ": " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/image/{imageId}")
    public ResponseEntity<byte[]> getImage(@PathVariable Integer imageId) {
        try {
            System.out.println("GET /image/" + imageId + " - Fetching image data");
            byte[] imageData = saleitemImageService.getImageData(imageId);
            SaleitemImage image = saleitemImageService.getImageById(imageId);
            
            return ResponseEntity.ok()
                    .contentType(org.springframework.http.MediaType.parseMediaType(image.getMimeType()))
                    .body(imageData);
        } catch (Exception e) {
            System.err.println("Error fetching image data for image " + imageId + ": " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @PostMapping("/images/{saleitemId}")
    public ResponseEntity<ImageUploadResponse> uploadImage(
            @PathVariable Integer saleitemId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "isPrimary", required = false) Boolean isPrimary) {
        
        try {
            ImageUploadResponse response = saleitemImageService.uploadImage(saleitemId, file, isPrimary);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/images/{imageId}")
    public ResponseEntity<Void> deleteImage(@PathVariable Integer imageId) {
        try {
            saleitemImageService.deleteImage(imageId);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}

