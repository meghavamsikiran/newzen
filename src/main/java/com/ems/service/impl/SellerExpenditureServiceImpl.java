package com.ems.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ems.entity.SellerExpenditure;
import com.ems.repository.SellerExpenditureRepository;
import com.ems.service.SellerExpenditureService;

@Service
@Transactional
public class SellerExpenditureServiceImpl implements SellerExpenditureService {

    private final SellerExpenditureRepository sellerExpenditureRepository;

    @Autowired
    public SellerExpenditureServiceImpl(SellerExpenditureRepository sellerExpenditureRepository) {
        this.sellerExpenditureRepository = sellerExpenditureRepository;
    }

    @Override
    public void saveExpenditure(SellerExpenditure expenditure) {
        sellerExpenditureRepository.save(expenditure);
    }
    
    @Override
    public List<SellerExpenditure> getAllSellerExpenditures() {
        return sellerExpenditureRepository.findAll();
    }

    @Override
    public SellerExpenditure findById(int id) {
        Optional<SellerExpenditure> expenditure = sellerExpenditureRepository.findById(id);
        return expenditure.orElse(null);
    }

    @Override
    public void deleteExpenditure(int id) {
        sellerExpenditureRepository.deleteById(id);
    }
}
