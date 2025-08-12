package sit.int221.backend.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ImageUploadResponse {
    private Integer id;
    private String imageUrl;
    private String fileName;
    private Long fileSize;
    private String mimeType;
    private Boolean isPrimary;
    private Integer sortOrder;
}

