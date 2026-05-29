package com.ems.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.beans.factory.annotation.Value;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

import com.ems.entity.Login;
import com.ems.service.LoginService;

import jakarta.servlet.http.HttpSession;

@Controller
public class SettingsController {

    @Autowired
    private LoginService loginService;

    @Value("${upload.dir}")
    private String uploadDir;

    @GetMapping("/settings")
    public String showSettings(HttpSession session, Model model) {
        String username = (String) session.getAttribute("username");
        if (username != null) {
            Login user = loginService.findByUsername(username);
            model.addAttribute("adminEmail", user.getEmail());
            model.addAttribute("adminUsername", user.getUsername());
            model.addAttribute("profileImage", user.getProfileImage());
        }
        return "settings";
    }

    @PostMapping("/updateSettings")
    public String updateSettings(@RequestParam("email") String email,
                                 @RequestParam(value = "newPassword", required = false) String newPassword,
                                 @RequestParam(value = "profileImage", required = false) MultipartFile profileImage,
                                 HttpSession session,
                                 jakarta.servlet.http.HttpServletRequest request,
                                 RedirectAttributes redirectAttrs) {
        String username = (String) session.getAttribute("username");
        if (username != null) {
            Login user = loginService.findByUsername(username);
            user.setEmail(email);
            
            if (newPassword != null && !newPassword.trim().isEmpty()) {
                user.setPassword(hashPassword(newPassword));
            }
            
            if (profileImage != null && !profileImage.isEmpty()) {
                try {
                    String originalFilename = profileImage.getOriginalFilename();
                    String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
                    String newFilename = UUID.randomUUID().toString() + extension;
                    
                    Path uploadPath = Paths.get(uploadDir);
                    if (!Files.exists(uploadPath)) {
                        Files.createDirectories(uploadPath);
                    }
                    
                    Path filePath = uploadPath.resolve(newFilename);
                    profileImage.transferTo(filePath.toFile());
                    user.setProfileImage(newFilename);
                    session.setAttribute("profileImage", newFilename);
                } catch (IOException e) {
                    redirectAttrs.addFlashAttribute("error", "Failed to upload profile image.");
                    e.printStackTrace();
                }
            }
            
            loginService.save(user);
            redirectAttrs.addFlashAttribute("success", "Settings updated successfully.");
        }
        
        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/dashboard");
    }
    
    private String hashPassword(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException("Error hashing password", e);
        }
    }
}
