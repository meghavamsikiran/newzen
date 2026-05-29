package com.ems.service;

import java.util.List;
import com.ems.entity.SellerExpenditure;

public interface SellerExpenditureService {
    void saveExpenditure(SellerExpenditure expenditure);
    List<SellerExpenditure> getAllSellerExpenditures();
    SellerExpenditure findById(int id);
    void deleteExpenditure(int id);
}
