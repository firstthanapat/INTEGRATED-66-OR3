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

    //need to update อันนี้มั่วๆไปก่อน
    @GetMapping("/images/{saleitemId}")
    public ResponseEntity<List<SaleitemImage>> getImages(@PathVariable Integer saleitemId) {
        List<SaleitemImage> images = saleitemImageService.getImagesBySaleitemId(saleitemId);
        return ResponseEntity.ok(images);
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
}

