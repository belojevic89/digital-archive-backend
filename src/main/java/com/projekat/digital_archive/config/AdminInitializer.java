package com.projekat.digital_archive.config;

import com.projekat.digital_archive.entity.Role;
import com.projekat.digital_archive.entity.User;
import com.projekat.digital_archive.repository.UserRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class AdminInitializer implements CommandLineRunner {

    private static final Logger logger =
            LoggerFactory.getLogger(AdminInitializer.class);

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    @Value("${DMS_ADMIN_EMAIL:}")
    private String adminEmail;

    @Value("${DMS_ADMIN_PASSWORD:}")
    private String adminPassword;

    @Value("${DMS_ADMIN_FIRST_NAME:}")
    private String adminFirstName;

    @Value("${DMS_ADMIN_LAST_NAME:}")
    private String adminLastName;

    public AdminInitializer(
            UserRepository userRepository,
            BCryptPasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {



        // Ako tabela users već ima korisnike, ne kreiramo novog ADMIN-a.
        if (userRepository.count() > 0) {
            logger.info("Users already exist. Admin initialization skipped.");
            return;
        }

        // Provjera konfiguracije početnog administratora.
        if (adminEmail.isBlank()
                || adminPassword.isBlank()
                || adminFirstName.isBlank()
                || adminLastName.isBlank()) {

            logger.warn(
                    "No users found. Admin account was not created. " +
                            "Configure DMS_ADMIN environment variables."
            );
            return;
        }

        // Kreiranje početnog ADMIN naloga.
        User admin = new User();

        admin.setIme(adminFirstName);
        admin.setPrezime(adminLastName);
        admin.setEmail(adminEmail);
        admin.setPassword(passwordEncoder.encode(adminPassword));
        admin.setRole(Role.ADMIN);

        userRepository.save(admin);

        logger.info("Initial ADMIN account successfully created.");
    }
}