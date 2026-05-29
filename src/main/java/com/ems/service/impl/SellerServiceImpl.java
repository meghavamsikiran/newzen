package com.ems.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ems.entity.Seller;
import com.ems.exception.DataConflictException;
import com.ems.repository.SellerExpenditureRepository;
import com.ems.repository.SellerRepo;
import com.ems.service.SellerService;

@Service
@Transactional
public class SellerServiceImpl implements SellerService {
    
    @Autowired
    private SellerRepo repo;
    
    @Autowired
    private SellerExpenditureRepository sellerExpenditureRepo;
    
    @Override
    public void addSeller(Seller seller) {
        repo.save(seller);
    }
    
    @Override
    public List<Seller> getAllSellers() {
        return repo.findAll();
    }
    
    @Override
    public Seller findById(int id) {
        Optional<Seller> seller = repo.findById(id);
        return seller.orElse(null);
    }
    
    @Override
    public void deleteSeller(int id) {
        List<com.ems.entity.SellerExpenditure> expenditures = sellerExpenditureRepo.findAll().stream()
            .filter(e -> e.getSeller().getId() == id)
            .toList();
        sellerExpenditureRepo.deleteAll(expenditures);
        repo.deleteById(id);
    }
    
    @Override
    public void updateSeller(Seller seller) {
        repo.save(seller);
    }
}
