package sit.int221.backend.services;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sit.int221.backend.dtos.SaleitemDTO;
import sit.int221.backend.repositories.SaleitemRepository;

import java.util.List;
import java.util.stream.Collectors;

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



}
