package sit.int221.backend.dtos;

public class SaleItemSellerDTO {
    private Long id;
    private String model;
    private String brandName;
    private Long price;
    private Long storageGb;
    private Long ramGb;
    private String color;
    private SellerDTO seller;

    // Getters and setters
    public static class SellerDTO {
        private Long id;
        private String userName;

        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        public String getUserName() { return userName; }
        public void setUserName(String userName) { this.userName = userName; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public String getBrandName() { return brandName; }
    public void setBrandName(String brandName) { this.brandName = brandName; }
    public Long getPrice() { return price; }
    public void setPrice(Long price) { this.price = price; }
    public Long getStorageGb() { return storageGb; }
    public void setStorageGb(Long storageGb) { this.storageGb = storageGb; }
    public Long getRamGb() { return ramGb; }
    public void setRamGb(Long ramGb) { this.ramGb = ramGb; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
    public SellerDTO getSeller() { return seller; }
    public void setSeller(SellerDTO seller) { this.seller = seller; }
}
