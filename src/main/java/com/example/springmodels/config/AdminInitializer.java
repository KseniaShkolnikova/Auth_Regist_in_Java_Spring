package com.example.springmodels.config;

import com.example.springmodels.models.ModelUser;
import com.example.springmodels.models.RoleEnum;
import com.example.springmodels.repos.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
public class AdminInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.findByUsername("admin") == null) {
            ModelUser admin = new ModelUser();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setFullName("Администратор Системы");
            admin.setEmail("admin@fitness.com");
            admin.setPhone("+79999999999");
            admin.setActive(true);
            admin.setRoles(Collections.singleton(RoleEnum.ADMIN));

            userRepository.save(admin);
        }

        if (userRepository.findByUsername("trainer") == null) {
            ModelUser trainer = new ModelUser();
            trainer.setUsername("trainer");
            trainer.setPassword(passwordEncoder.encode("trainer123"));
            trainer.setFullName("Иван Тренеров");
            trainer.setEmail("trainer@fitness.com");
            trainer.setPhone("+78888888888");
            trainer.setActive(true);
            trainer.setRoles(Collections.singleton(RoleEnum.TRAINER));

            userRepository.save(trainer);
        }

        if (userRepository.findByUsername("client") == null) {
            ModelUser client = new ModelUser();
            client.setUsername("client");
            client.setPassword(passwordEncoder.encode("client123"));
            client.setFullName("Петр Клиентов");
            client.setEmail("client@fitness.com");
            client.setPhone("+77777777777");
            client.setActive(true);
            client.setRoles(Collections.singleton(RoleEnum.CLIENT));

            userRepository.save(client);

        }
    }
}