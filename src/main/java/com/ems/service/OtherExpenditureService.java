package com.ems.service;

import java.util.List;
import com.ems.entity.OtherExpenditure;

public interface OtherExpenditureService {
    void saveExpenditure(OtherExpenditure expenditure);
    List<OtherExpenditure> getAllOtherExpenditures();
    OtherExpenditure findById(int id);
    void deleteExpenditure(int id);
}
