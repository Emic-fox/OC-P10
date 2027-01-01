package com.ycyw.users;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import lombok.RequiredArgsConstructor;

/** Crée les comptes de démonstration au premier démarrage, seulement si le profil « demo » est actif. */
@Component
@Profile("demo")
@RequiredArgsConstructor
class DemoUsersLoader implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.demo-password}")
    private String demoPassword;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        String hash = passwordEncoder.encode(demoPassword);
        userRepository.saveAll(List.of(
                new User("claire@example.com", hash, "Claire", "Martin", Role.CUSTOMER),
                new User("paul@example.com", hash, "Paul", "Durand", Role.CUSTOMER),
                new User("sofia@example.com", hash, "Sofia", "Garcia", Role.ADVISOR),
                new User("martin@example.com", hash, "Martin", "Dupont", Role.ADVISOR)));
    }
}