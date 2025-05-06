package sit.int221.backend.services;

import java.util.List;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import sit.int221.backend.entities.Saleitem;
import sit.int221.backend.exceptions.ItemNotFoundException;
import sit.int221.backend.repositories.SaleitemRepository;




@Service
public class SaleitemService {
    @Autowired
    private SaleitemRepository saleitemRepository;

    public SaleitemService(SaleitemRepository saleitemRepository) {
        this.saleitemRepository = saleitemRepository;
    }

    public List<Saleitem> getAllSaleitem() {
        return saleitemRepository.findAll();
    }

    public Saleitem getSaleItemById(Integer id) {
        return saleitemRepository.findById(id)
                .orElseThrow(() -> new ItemNotFoundException("Sale item id " + id + " does not exist"));
    }






}
