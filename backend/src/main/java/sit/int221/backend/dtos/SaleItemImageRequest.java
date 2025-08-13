package sit.int221.backend.dtos;

import org.springframework.web.multipart.MultipartFile;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SaleItemImageRequest {
    private Integer order;
    private String fileName;
    private String status;
    private MultipartFile imageFile;
}
