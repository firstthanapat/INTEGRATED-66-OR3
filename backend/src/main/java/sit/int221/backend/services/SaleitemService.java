package sit.int221.backend.services;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import sit.int221.backend.dtos.SaleitemDTO;
import sit.int221.backend.entities.Saleitem;
import sit.int221.backend.exceptions.ItemNotFoundException;
import sit.int221.backend.repositories.SaleitemRepository;




@Service
public class SaleitemService {
    @Autowired
    private SaleitemRepository saleitemRepository;
    @Autowired
    private ModelMapper modelMapper;

    public List<SaleitemDTO> getAllSaleitem() {
        return saleitemRepository.findAll().stream()
                .map(item -> modelMapper.map(item, SaleitemDTO.class))
                .toList();
    }
    
public SaleitemDTO getSaleItemById(Integer id) {
    Saleitem item = saleitemRepository.findById(id)
        .orElseThrow(() -> new ItemNotFoundException("The requested sale item does not exist"));
    return mapToDTO(item);
}

private SaleitemDTO mapToDTO(Saleitem item) {
    SaleitemDTO dto = new SaleitemDTO();
    dto.setId(item.getId());
    dto.setModel(item.getModel());
    dto.setBrandName(item.getBrand().getName());
    dto.setDescription(item.getDescription());
    dto.setPrice(item.getPrice());
    dto.setRamGb(item.getRamGb());
    dto.setStorageGb(item.getStorageGb());
    dto.setColor(item.getColor());
    
    dto.setScreenSizeInch(item.getScreenSizeInch() != null ? item.getScreenSizeInch().doubleValue() : null);

    dto.setQuantity(item.getQuantity());
    return dto;
}



}
