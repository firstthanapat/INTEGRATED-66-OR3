package sit.int221.backend.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SaleItemDetailForCreateOrUpdateDto {
    private String model;
    private String description;
    private Integer price;
    private Integer ramGb;
    private Double screenSizeInch;
    private Integer quantity;
    private Integer storageGb;
    private String color;
    private BrandDto brand;
    private Integer noofSaleItems;
    
    @Getter
    @Setter
    public static class BrandDto {
        private Integer id;
        private String name;
    }
}
