package sit.int221.backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import sit.int221.backend.dtos.ImageUploadResponse;
import sit.int221.backend.dtos.ImageUpdateRequest;
import sit.int221.backend.entities.Saleitem;
import sit.int221.backend.entities.SaleitemImage;
import sit.int221.backend.repositories.SaleitemImageRepository;
import sit.int221.backend.repositories.SaleitemRepository;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Service
public class SaleitemImageService {

    @Autowired
    private SaleitemImageRepository imageRepository;

    @Autowired
    private SaleitemRepository saleitemRepository;

    @Autowired
    private GoogleCloudStorageService googleCloudStorageService;

    public List<SaleitemImage> getImagesBySaleitemId(Integer saleitemId) {
        return imageRepository.findImagesBySaleitemIdOrdered(saleitemId);
    }

    @Transactional
    public ImageUploadResponse uploadImage(Integer saleitemId, MultipartFile file, Boolean isPrimary) throws IOException {
        // หา saleitem ด้วย id ก่อน
        Saleitem saleitem = saleitemRepository.findById(saleitemId)
                .orElseThrow(() -> new RuntimeException("Saleitem not found"));

        // Validate file
        validateImageFile(file);

        // Upload to Google Cloud Storage
        String folder = "saleitems/" + saleitemId;
        String imageUrl = googleCloudStorageService.uploadFile(file, folder);
        String imageKey = extractImageKeyFromUrl(imageUrl);

        // Create image entity
        SaleitemImage image = new SaleitemImage();
        image.setSaleitem(saleitem);
        image.setImageUrl(imageUrl);
        image.setImageKey(imageKey);
        image.setFileName(file.getOriginalFilename());
        image.setFileSize(file.getSize());
        image.setMimeType(file.getContentType());

        // ยังงงๆอยู่ อาจจะต้องลองไปทำใน frontend ก่อน
        if (isPrimary != null && isPrimary) {
            // Remove existing primary image
            Optional<SaleitemImage> existingPrimary = imageRepository.findBySaleitemIdAndIsPrimaryTrue(saleitemId);
            existingPrimary.ifPresent(existing -> {
                existing.setIsPrimary(false);
                imageRepository.save(existing);
            });
            image.setIsPrimary(true);
        } else {
            image.setIsPrimary(false);
        }

        // Set sort order
        List<SaleitemImage> existingImages = imageRepository.findBySaleitemIdOrderBySortOrderAsc(saleitemId);
        image.setSortOrder(existingImages.size());

        SaleitemImage savedImage = imageRepository.save(image);

        return new ImageUploadResponse(
                savedImage.getId(),
                savedImage.getImageUrl(),
                savedImage.getFileName(),
                savedImage.getFileSize(),
                savedImage.getMimeType(),
                savedImage.getIsPrimary(),
                savedImage.getSortOrder()
        );
    }

    // เช็ครูปว่าเป็นตาม condition มั้ย file ต้องไม่เกิน 2MB 
    //เช็ค type ด้วย
    private void validateImageFile(MultipartFile file) {
        System.out.println("validateImageFile: " + (file != null ? file.getOriginalFilename() : "null"));
        if (file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }
        String contentType = file.getContentType();
        System.out.println("File contentType: " + contentType);
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new RuntimeException("File must be an image");
        }
        if (file.getSize() > 2 * 1024 * 1024) {
            throw new RuntimeException("File size must be less than 2MB");
        }
    }
    //handle pull url image from google cloud storage
    private String extractImageKeyFromUrl(String imageUrl) {
        // Extract key from URL like: https://storage.googleapis.com/bucket-name/folder/filename
        String[] parts = imageUrl.split("/");
        if (parts.length >= 5) {
            StringBuilder key = new StringBuilder();
            for (int i = 4; i < parts.length; i++) {
                if (i > 4) key.append("/");
                key.append(parts[i]);
            }
            return key.toString();
        }
        throw new RuntimeException("Invalid image URL format");
    }

    @Transactional
    public void deleteImage(Integer imageId) {
        SaleitemImage image = imageRepository.findById(imageId)
                .orElseThrow(() -> new RuntimeException("Image not found"));

        // Delete from Google Cloud Storage
        try {
            googleCloudStorageService.deleteFile(image.getImageKey());
        } catch (Exception e) {
            // Log error but continue with database deletion
            System.err.println("Failed to delete image from storage: " + e.getMessage());
        }

        // Delete from database
        imageRepository.delete(image);
    }

    public SaleitemImage getImageById(Integer imageId) {
        return imageRepository.findById(imageId)
                .orElseThrow(() -> new RuntimeException("Image not found"));
    }

    public byte[] getImageData(Integer imageId) throws IOException {
        SaleitemImage image = getImageById(imageId);
        return googleCloudStorageService.downloadFile(image.getImageKey());
    }
}
