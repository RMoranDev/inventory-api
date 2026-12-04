package com.inventory.api.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.inventory.api.model.entities.User;
import com.inventory.api.model.enums.Role;
import com.inventory.api.repository.UserRepository;

@Configuration
public class AdminSeed {

    @Bean
    CommandLineRunner createAdmin(UserRepository repo, PasswordEncoder encoder,
                                  @Value("${app.admin.email}") String email,
                                  @Value("${app.admin.password}") String password) {
        return args -> {
            if (password.isBlank() || repo.existsByEmail(email)) return;

            User admin = new User();
            admin.setName("Administrador");
            admin.setEmail(email);
            admin.setPassword(encoder.encode(password));
            admin.setRole(Role.ADMIN);
            repo.save(admin);
        };
    }
}