package sit.int221.backend.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.Instant;

@Data
@NoArgsConstructor
// @AllArgsConstructor
public class ImageDisplayDTO {
    // private Integer id;
    // private Integer saleitemId;
    private String imageUrl;
    // private String imageKey;
    private String fileName;
    // private Long fileSize;
    // private String mimeType;
    // private Boolean isPrimary;
    // private Integer sortOrder;
    private Integer imageViewOrder;
    
    public ImageDisplayDTO(String fileName, Integer imageViewOrder) {
        this.fileName = fileName;
        this.imageViewOrder = imageViewOrder;
    }
    
    public ImageDisplayDTO(String fileName, Integer imageViewOrder, String imageUrl) {
        this.fileName = fileName;
        this.imageViewOrder = imageViewOrder;
        this.imageUrl = imageUrl;
    }
    
    // private Instant updatedOn;
    
    // // Additional fields for frontend display
    // private String displayUrl; // Full URL for frontend to display
    // private String thumbnailUrl; // Thumbnail URL if needed
    // private String uploadTime; // Formatted upload time
    // private String fileSizeFormatted; // Formatted file size (e.g., "2.1 MB")
    
    // Constructor for simplified v2 API response
  
}

