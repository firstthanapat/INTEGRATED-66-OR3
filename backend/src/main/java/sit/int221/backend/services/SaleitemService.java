package sit.int221.backend.services;

import java.util.List;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import sit.int221.backend.dtos.SaleItemDetailDTO;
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

    public SaleItemDetailDTO getSaleItemById(Integer id) {
        Saleitem saleitem = saleitemRepository.findById(id)
                .orElseThrow(() -> new ItemNotFoundException("Sale item id " + id + " does not exist"));
        return modelMapper.map(saleitem, SaleItemDetailDTO.class);
    }






}
