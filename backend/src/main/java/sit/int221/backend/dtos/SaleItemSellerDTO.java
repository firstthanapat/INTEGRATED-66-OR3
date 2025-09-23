
package sit.int221.backend.dtos;

import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;

@Getter
@Setter
@AllArgsConstructor
public class SaleItemSellerDTO {
	private Integer id;
	private String model;
	private String brandName;
	private Integer price;
	private Integer storageGb;
	private Integer ramGb;
	private String color;
	private SellerDTO seller;
}
