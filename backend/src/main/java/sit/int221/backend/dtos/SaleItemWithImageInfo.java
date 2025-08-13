package sit.int221.backend.dtos;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SaleItemWithImageInfo {
    private SaleItemDetailForCreateOrUpdateDto saleItem;
    private List<SaleItemImageRequest> imageInfos;
    
}
