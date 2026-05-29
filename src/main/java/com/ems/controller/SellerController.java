package com.ems.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ems.entity.Seller;
import com.ems.service.SellerService;

@Controller
public class SellerController {
    
    @Autowired
    private SellerService service;
    
    @GetMapping("/sellers")
    public String sellersHome(Model m) {
        List<Seller> sellers = service.getAllSellers();
        m.addAttribute("sellers", sellers);
        return "sellers"; 
    }

    @GetMapping("/addseller")
    public String addSellerForm() {
        return "addseller";
    }
    
    @PostMapping("/sellerregister")
    public String sellerRegister(@ModelAttribute Seller seller) {
        service.addSeller(seller);
        return "redirect:/sellers"; 
    }
    
    @GetMapping("/editseller/{id}")
    public String editSeller(@PathVariable int id, Model m) {
        Seller seller = service.findById(id);
        m.addAttribute("seller", seller);
        return "editseller";
    }
    
    @PostMapping("/updateseller")
    public String updateSeller(@ModelAttribute Seller seller) {
        service.updateSeller(seller);
        return "redirect:/sellers"; 
    }
    
    @PostMapping("/deleteseller/{id}")
	public String deleteSeller(@PathVariable int id, RedirectAttributes redirectAttrs) {
        try {
            service.deleteSeller(id);
            redirectAttrs.addFlashAttribute("success", "Seller deleted successfully");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "Cannot delete seller: " + e.getMessage());
        }
        return "redirect:/sellers"; 
    }
}
