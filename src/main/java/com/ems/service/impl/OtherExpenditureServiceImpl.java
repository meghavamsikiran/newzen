package com.ems.service.impl;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ems.entity.OtherExpenditure;
import com.ems.repository.OtherExpenditureRepository;
import com.ems.service.OtherExpenditureService;

@Service
@Transactional
public class OtherExpenditureServiceImpl implements OtherExpenditureService {

    private final OtherExpenditureRepository otherExpenditureRepository;

    @Autowired
    public OtherExpenditureServiceImpl(OtherExpenditureRepository otherExpenditureRepository) {
        this.otherExpenditureRepository = otherExpenditureRepository;
    }

    @Override
    public void saveExpenditure(OtherExpenditure expenditure) {
        otherExpenditureRepository.save(expenditure);
    }

    @Override
    public List<OtherExpenditure> getAllOtherExpenditures() {
        return otherExpenditureRepository.findAll();
    }

    @Override
    public OtherExpenditure findById(int id) {
        Optional<OtherExpenditure> expenditure = otherExpenditureRepository.findById(id);
        return expenditure.orElse(null);
    }

    @Override
    public void deleteExpenditure(int id) {
        otherExpenditureRepository.deleteById(id);
    }
}
