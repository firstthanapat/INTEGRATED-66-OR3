package sit.int221.backend.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ImageUpdateRequest {
    private String action; // "keep", "delete", "replace", "add"
    private String fileName; // สำหรับ keep, delete, replace
    private Integer imageViewOrder; // ตำแหน่งใหม่
    private String uploadKey; // optional สำหรับ map กับไฟล์
}

