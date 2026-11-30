package com.projeto.Best.Bricks.config;

import com.projeto.Best.Bricks.service.CustomerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class AdminBootstrapConfig implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapConfig.class);

    private final CustomerService customerService;

    @Value("${bestbricks.admin.name:Administrador Best Bricks}")
    private String adminName;

    @Value("${bestbricks.admin.email:}")
    private String adminEmail;

    @Value("${bestbricks.admin.password:}")
    private String adminPassword;

    public AdminBootstrapConfig(CustomerService customerService) {
        this.customerService = customerService;
    }

    @Override
    public void run(String... args) {
        if (adminEmail == null || adminEmail.isBlank() || adminPassword == null || adminPassword.isBlank()) {
            log.info("Variavel ADMIN_PASSWORD nao definida; criacao automatica de administrador ignorada.");
            return;
        }

        String normalizedEmail = adminEmail.trim().toLowerCase();
        if (customerService.findOptionalByEmail(normalizedEmail).isPresent()) {
            return;
        }

        customerService.createAdminIfAbsent(adminName, normalizedEmail, adminPassword);
        log.info("Conta administrativa inicial criada para {}", normalizedEmail);
    }
}
