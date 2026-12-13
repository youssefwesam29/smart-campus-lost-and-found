package com.campus.campuslostfound.config;

import com.campus.campuslostfound.model.User;
import com.campus.campuslostfound.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Override
    public void run(String... args) throws Exception {
        if (!userRepository.existsByEmail("admin@campus.edu")) {
            User admin = new User();
            admin.setName("System Admin");
            admin.setEmail("admin@campus.edu");
            admin.setPassword("admin123");
            admin.setRole("ADMIN");
            
            userRepository.save(admin);
            System.out.println("--> Default Admin account created (admin@campus.edu / admin123)");
        }
    }
}