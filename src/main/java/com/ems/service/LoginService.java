package com.ems.service;

import com.ems.entity.Login;

public interface LoginService {
    Login findByUsername(String username);
    Login findByEmail(String email);
    Login findByResetToken(String resetToken);
    void save(Login login);
}
