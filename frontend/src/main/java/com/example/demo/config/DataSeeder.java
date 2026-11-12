package com.example.demo.config;

import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import com.example.demo.service.DemoDataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/** Runs once at every startup: creates the admin user, and (if SEED_DEMO=true) the demo catalog. */
@Component
public class DataSeeder implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final DemoDataService demoData;
    private final String adminEmail;
    private final String adminPassword;
    private final boolean seedDemo;

    public DataSeeder(UserRepository users, PasswordEncoder encoder, DemoDataService demoData,
                      @Value("${app.admin.email}") String adminEmail,
                      @Value("${app.admin.password}") String adminPassword,
                      @Value("${app.seed-demo}") boolean seedDemo) {
        this.users = users; this.encoder = encoder; this.demoData = demoData;
        this.adminEmail = adminEmail; this.adminPassword = adminPassword; this.seedDemo = seedDemo;
    }

    @Override
    public void run(String... args) {
        if (adminPassword == null || adminPassword.isBlank()) {
            log.warn("ADMIN_PASSWORD is not set, so no admin user was created.");
        } else if (!users.existsByEmail(adminEmail)) {
            User admin = new User();
            admin.setName("Admin");
            admin.setEmail(adminEmail);
            admin.setPasswordHash(encoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);
            users.save(admin);
            log.info("Created admin user {}", adminEmail);
        }
        if (seedDemo) log.info("Demo data: {}", demoData.seed());
    }
}
