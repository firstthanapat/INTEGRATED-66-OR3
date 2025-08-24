package sit.int221.backend.dtos;

import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Getter
@Setter
public class SaleItemImagesUpdateRequest {
    private List<ImageUpdateRequest> images;
}

