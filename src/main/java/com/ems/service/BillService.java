package com.ems.service;

import java.util.List;
import com.ems.entity.Bill;

public interface BillService {
    List<Bill> getAllBills();
    void addBill(Bill bill);
    Bill getBillById(int id);
    void updateBill(Bill bill);
    void deleteBill(int id);
    Bill save(Bill billObj);
}
