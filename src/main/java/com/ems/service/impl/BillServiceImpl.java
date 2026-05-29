package com.ems.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ems.entity.Bill;
import com.ems.repository.BillRepository;
import com.ems.service.BillService;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class BillServiceImpl implements BillService {

    @Autowired
    private BillRepository billRepository;

    @Override
    public List<Bill> getAllBills() {
        return (List<Bill>) billRepository.findAll();
    }

    @Override
    public void addBill(Bill bill) {
        billRepository.save(bill);
    }

    @Override
    public Bill getBillById(int id) {
        return billRepository.findById(id).orElseThrow(() -> new RuntimeException("Bill not found with id: " + id));
    }

    @Override
    public void updateBill(Bill bill) {
        billRepository.save(bill);
    }

    @Override
    public void deleteBill(int id) {
        billRepository.deleteById(id);
    }
    
    @Override
    public Bill save(Bill billObj) {
        return billRepository.save(billObj);
    }
}
