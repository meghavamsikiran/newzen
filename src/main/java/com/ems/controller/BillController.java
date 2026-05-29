package com.ems.controller;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import org.springframework.http.MediaType;

import org.apache.tomcat.util.http.fileupload.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.ems.entity.Bill;
import com.ems.util.FileUploadUtil;
import com.ems.service.BillService;
import com.ems.entity.Seller;
import com.ems.service.SellerService;

import jakarta.servlet.http.HttpServletResponse;

@Controller
public class BillController {
    
    @Autowired
    private BillService billService;

    @Autowired
    private SellerService sellerService;

    @Value("${upload.dir}")
    private String uploadDir;
    
    @GetMapping("/bills")
    public String showBills(Model model) {
        List<Bill> bills = billService.getAllBills();
        model.addAttribute("bills", bills);
        return "bills";
    }

    @GetMapping("/addbill")
    public String addBillForm(Model model) {
        List<Seller> sellers = sellerService.getAllSellers();
        model.addAttribute("sellers", sellers);
        model.addAttribute("bill", new Bill());
        return "addbill";
    }

    @PostMapping("/billregister")
    public String registerBill(@ModelAttribute Bill bill, @RequestParam("image")MultipartFile multiPartFile, RedirectAttributes redirectAttrs) throws IOException {
        if (bill.getRate() < 0 || bill.getWeight() < 0) {
            redirectAttrs.addFlashAttribute("error", "Rate and Weight cannot be negative.");
            return "redirect:/addbill";
        }
        if(!multiPartFile.isEmpty())
        {
        	String originalFilename = StringUtils.cleanPath(multiPartFile.getOriginalFilename());
            if (originalFilename.length() > 45) {
                originalFilename = originalFilename.substring(originalFilename.length() - 45);
            }
            String shortUuid = java.util.UUID.randomUUID().toString().substring(0, 8);
            String fileName = shortUuid + "_" + originalFilename;
        	bill.setPhotos(fileName);
        	Bill savedBill= billService.save(bill);
        	String upload= uploadDir + "images/"+savedBill.getId();
        	
        	FileUploadUtil.saveFile(upload, fileName, multiPartFile);
        } else {
            billService.addBill(bill);
        }
        redirectAttrs.addFlashAttribute("success", "Bill registered successfully.");
        return "redirect:/bills";
    }

    @GetMapping("/editbill/{id}")
    public String editBill(@PathVariable int id, Model model) {
        List<Seller> sellers = sellerService.getAllSellers();
        model.addAttribute("sellers", sellers);
    	Bill bill = billService.getBillById(id); 
        model.addAttribute("bill", bill);
        return "editbill";
    }

    @PostMapping("/updatebill")
    public String updateBill(@ModelAttribute Bill bill, @RequestParam("image") MultipartFile multiPartFile, RedirectAttributes redirectAttrs) throws IOException {
        if (bill.getRate() < 0 || bill.getWeight() < 0) {
            redirectAttrs.addFlashAttribute("error", "Rate and Weight cannot be negative.");
            return "redirect:/editbill/" + bill.getId();
        }
        if (!multiPartFile.isEmpty()) {
            String originalFilename = StringUtils.cleanPath(multiPartFile.getOriginalFilename());
            if (originalFilename.length() > 45) {
                originalFilename = originalFilename.substring(originalFilename.length() - 45);
            }
            String shortUuid = java.util.UUID.randomUUID().toString().substring(0, 8);
            String fileName = shortUuid + "_" + originalFilename;
            bill.setPhotos(fileName);
            String upload = uploadDir + "images/" + bill.getId();
            FileUploadUtil.saveFile(upload, fileName, multiPartFile);
        }
        billService.updateBill(bill);
        redirectAttrs.addFlashAttribute("success", "Bill updated successfully.");
        return "redirect:/bills";
    }


    @PostMapping("/deletebill/{id}")
    public String deleteBill(@PathVariable int id, RedirectAttributes redirectAttrs) {
        try {
            billService.deleteBill(id);
            redirectAttrs.addFlashAttribute("success", "Bill deleted successfully");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "Cannot delete bill: " + e.getMessage());
        }
        return "redirect:/bills";
    }
    
    @GetMapping("/download/{id}")
    public void downloadBillImage(@PathVariable int id, HttpServletResponse response) {
        Bill bill = billService.getBillById(id);
        if (bill != null && bill.getPhotos() != null) {
            String fileName = bill.getPhotos();
            try {
                response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
                response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"");
                InputStream inputStream = new FileInputStream(uploadDir + "images/" + id + "/" + fileName);
                IOUtils.copy(inputStream, response.getOutputStream());
                response.flushBuffer();
                inputStream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    @GetMapping("/viewbill/{id}")
    public void viewBillImage(@PathVariable int id, HttpServletResponse response) {
        Bill bill = billService.getBillById(id);
        if (bill != null && bill.getPhotos() != null) {
            String fileName = bill.getPhotos();
            try {
                String contentType = "image/jpeg";
                if (fileName.toLowerCase().endsWith(".png")) contentType = "image/png";
                response.setContentType(contentType);
                response.setHeader("Content-Disposition", "inline; filename=\"" + fileName + "\"");
                InputStream inputStream = new FileInputStream(uploadDir + "images/" + id + "/" + fileName);
                IOUtils.copy(inputStream, response.getOutputStream());
                response.flushBuffer();
                inputStream.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }
}
