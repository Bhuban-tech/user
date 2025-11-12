package com.example.demo;

import com.example.demo.Model.Role;
import com.example.demo.Model.User;
import com.example.demo.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Component;

import java.util.List;

@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }
}


@Component
class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Override
    public void run(String... args) {
        try {
            List<User> superAdmins = userRepository.findAllByRole(Role.SUPERADMIN);

            if (superAdmins.isEmpty()) {
                User newUser = new User();
                newUser.setEmail("superadmin@gmail.com");
                newUser.setRole(Role.SUPERADMIN);
                newUser.setName("Bhuban Bhandari");
                newUser.setProfile("/uploads/users/parrot.png");
                newUser.setPassword("$2y$10$H2GH2scP72fNvLRULfFrX.JfaNYfdgyyGx7kJG/rbKa5bCQ1AKN8u");

                userRepository.save(newUser);
                System.out.println("SUPERADMIN created successfully.");
            }

        } catch (Exception e) {
            System.err.println("Error : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
