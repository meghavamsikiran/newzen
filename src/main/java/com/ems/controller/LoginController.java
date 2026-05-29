package com.ems.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import com.ems.entity.Login;
import com.ems.service.LoginService;

import jakarta.servlet.http.HttpSession;

@Controller
public class LoginController {

    @Autowired
    private LoginService loginService;

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public ModelAndView login(@RequestParam String username, @RequestParam String password, HttpSession session) {
        Login user = loginService.findByUsername(username);
        if (user != null) {
            String hashedInput = hashPassword(password);
            // Check if password matches plaintext (migration) or hash
            if (user.getPassword().equals(password)) {
                user.setPassword(hashedInput);
                loginService.save(user); // migrate to hash
                session.setAttribute("username", user.getUsername());
                session.setAttribute("profileImage", user.getProfileImage());
                return new ModelAndView("redirect:/dashboard");
            } else if (user.getPassword().equals(hashedInput)) {
                session.setAttribute("username", user.getUsername());
                session.setAttribute("profileImage", user.getProfileImage());
                return new ModelAndView("redirect:/dashboard");
            }
        }
        ModelAndView mv = new ModelAndView("login");
        mv.addObject("error", true);
        return mv;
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

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
