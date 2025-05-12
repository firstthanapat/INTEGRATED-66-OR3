package sit.int221.backend.dtos;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SaleitemRequestDTO {
    private String model;
    private BrandDTO brand;
    private String description;
    private Integer price;
    private Integer ramGb;
    private Double screenSizeInch;
    private Integer quantity;
    private Integer storageGb;
    private String color;
    public void setModel(String model) {
        this.model = model != null ? model.trim() : null;
    }

    public void setDescription(String description) {
        this.description = description != null ? description.trim() : null;
    }

    public void setColor(String color) {
        this.color = color != null ? color.trim() : null;
    }
    public void setQuantity(Integer quantity) {
        this.quantity = (quantity != null && quantity >= 0) ? quantity : 1; // ถ้าค่า quantity เป็น null หรือ < 0 ให้ตั้งค่าเป็น 1
    }

} 