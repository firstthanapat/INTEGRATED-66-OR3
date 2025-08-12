package sit.int221.backend.dtos;

import lombok.Data;

@Data
public class ImageUpdateRequest {
    private Boolean isPrimary;
    private Integer sortOrder;
}

