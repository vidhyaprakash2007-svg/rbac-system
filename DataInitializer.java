package com.studentinfo.rbac.config;

import com.studentinfo.rbac.model.AppUser;
import com.studentinfo.rbac.repository.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner seedAdmin(AppUserRepository users, PasswordEncoder encoder) {
        return args -> {
            if (!users.existsByUsername("admin")) {
                AppUser admin = new AppUser();
                admin.setUsername("admin");
                admin.setEmail("admin@example.com");
                admin.setPassword(encoder.encode("ChangeMe123!"));
                admin.setRole("ADMIN");
                admin.setActive(true);
                users.save(admin);
            }
        };
    }
}
