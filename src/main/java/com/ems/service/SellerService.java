package com.ems.service;

import java.util.List;
import com.ems.entity.Seller;

public interface SellerService {
    void addSeller(Seller seller);
    List<Seller> getAllSellers();
    Seller findById(int id);
    void deleteSeller(int id);
    void updateSeller(Seller seller);
}
