package sit.int221.backend.dtos;

import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
public class SaleItemDetailDTO {
    private Integer id;
    private String model;
    private String brandName;
    private String description;
    private Integer price;
    private Integer ramGb;
    private Double screenSizeInch;
    private Integer quantity;
    private Integer storageGb;
    private String color;
    private List<ImageDisplayDTO> saleItemImages;
    private Instant createdOn;
    private Instant updatedOn;

    public void setQuantity(Integer quantity) {
        this.quantity = quantity == null ? 1 : quantity;
    }
}
