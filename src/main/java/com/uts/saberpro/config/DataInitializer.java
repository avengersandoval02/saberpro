package com.uts.saberpro.config;

import com.uts.saberpro.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder encoder;

    @Override
    public void run(String... args) {
        System.out.println("=== HASHES CORRECTOS ===");
        System.out.println("admin123   -> " + encoder.encode("admin123"));
        System.out.println("1098765432 -> " + encoder.encode("1098765432"));
        System.out.println("========================");
    }
}