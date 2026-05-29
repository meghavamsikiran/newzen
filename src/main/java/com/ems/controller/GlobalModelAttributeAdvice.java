package com.ems.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.ems.entity.Login;
import com.ems.service.LoginService;

import jakarta.servlet.http.HttpSession;

@ControllerAdvice
public class GlobalModelAttributeAdvice {

    @Autowired
    private LoginService loginService;

    @ModelAttribute("adminEmail")
    public String getAdminEmail(HttpSession session) {
        String username = (String) session.getAttribute("username");
        if (username != null) {
            Login user = loginService.findByUsername(username);
            if (user != null && user.getEmail() != null) {
                return user.getEmail();
            }
        }
        return "";
    }
}
