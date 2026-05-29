package com.ems.controller;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ems.entity.Login;
import com.ems.service.LoginService;
import com.ems.service.EmailService;

@Controller
public class ForgotPasswordController {

    @Autowired
    private LoginService loginService;

    @Autowired
    private EmailService emailService;

    @GetMapping("/forgot-password")
    public String showForgotPasswordForm() {
        return "forgot-password";
    }

    @PostMapping("/send-otp")
    public String sendOtp(@RequestParam("email") String email, RedirectAttributes redirectAttrs) {
        Login user = loginService.findByEmail(email);
        
        if (user == null) {
            redirectAttrs.addFlashAttribute("error", "Email not found in the system.");
            return "redirect:/forgot-password";
        }

        // Generate a 6-digit random OTP
        String otp = String.format("%06d", new java.util.Random().nextInt(1000000));
        user.setResetToken(otp);
        user.setTokenExpiry(LocalDateTime.now().plusMinutes(15)); // OTP valid for 15 minutes
        loginService.save(user);

        // Send the OTP via email
        try {
            emailService.sendOtpEmail(user.getEmail(), otp);
            redirectAttrs.addFlashAttribute("success", "OTP sent successfully to your registered email.");
        } catch (Exception e) {
            redirectAttrs.addFlashAttribute("error", "Failed to send OTP email. Please try again later.");
            e.printStackTrace();
        }
        
        return "redirect:/reset-password";
    }

    @GetMapping("/reset-password")
    public String showResetPasswordForm() {
        return "reset-password";
    }

    @PostMapping("/update-password")
    public String updatePassword(@RequestParam("token") String token, 
                                 @RequestParam("password") String password,
                                 RedirectAttributes redirectAttrs) {
        Login user = loginService.findByResetToken(token);
        
        if (user == null || user.getTokenExpiry().isBefore(LocalDateTime.now())) {
            redirectAttrs.addFlashAttribute("error", "Incorrect OTP entered. Please try again.");
            return "redirect:/reset-password";
        }
        
        user.setPassword(hashPassword(password));
        user.setResetToken(null);
        user.setTokenExpiry(null);
        loginService.save(user);
        
        redirectAttrs.addFlashAttribute("success", "Password has been reset successfully. Please log in.");
        return "redirect:/login";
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
