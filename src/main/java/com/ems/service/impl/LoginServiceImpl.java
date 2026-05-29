package com.ems.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ems.entity.Login;
import com.ems.repository.LoginRepository;
import com.ems.service.LoginService;

@Service
public class LoginServiceImpl implements LoginService {

    @Autowired
    private LoginRepository loginRepository;

    @Override
    public Login findByUsername(String username) {
        return loginRepository.findByUsername(username);
    }

    @Override
    public Login findByEmail(String email) {
        return loginRepository.findByEmail(email);
    }

    @Override
    public Login findByResetToken(String resetToken) {
        return loginRepository.findByResetToken(resetToken);
    }

    @Override
    public void save(Login login) {
        loginRepository.save(login);
    }
}
