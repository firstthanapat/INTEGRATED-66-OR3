package sit.int221.backend.dtos;

import lombok.Getter;
import lombok.Setter;
import java.time.Instant;

@Getter
@Setter
public class SaleItemImageResponse {
    private Integer id;
    private String fileName;
    private String imageUrl;
    private String imageKey;
    private Long fileSize;
    private String mimeType;
    private Boolean isPrimary;
    private Integer imageViewOrder;
    private String status;
    private Instant createdOn;
    private Instant updatedOn;
}

