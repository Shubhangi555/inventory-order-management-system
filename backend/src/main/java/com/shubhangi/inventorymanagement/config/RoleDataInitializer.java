
package com.shubhangi.inventorymanagement.config;

import com.shubhangi.inventorymanagement.entity.Role;
import com.shubhangi.inventorymanagement.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class RoleDataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;

    public RoleDataInitializer(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    // Runs automatically after the Spring application starts.
    // Creates default roles only when they do not already exist.
    @Override
    public void run(String... args) {

        if (roleRepository.findByName("ADMIN").isEmpty()) {
            roleRepository.save(new Role("ADMIN"));
        }

        if (roleRepository.findByName("STAFF").isEmpty()) {
            roleRepository.save(new Role("STAFF"));
        }
    }
}
