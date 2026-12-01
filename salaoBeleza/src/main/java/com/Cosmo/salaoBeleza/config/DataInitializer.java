package com.Cosmo.salaoBeleza.config;

import com.Cosmo.salaoBeleza.model.Usuario;
import com.Cosmo.salaoBeleza.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Value("${app.admin.nome}")
    private String adminNome;

    @Value("${app.admin.email}")
    private String adminEmail;

    @Value("${app.admin.senha}")
    private String adminSenha;

    @Bean
    public CommandLineRunner criarAdminInicial(UsuarioRepository usuarioRepository,
                                              PasswordEncoder passwordEncoder) {
        return args -> {
            if (!usuarioRepository.existsByPerfil("ADMIN")) {
                String senhaCriptografada = passwordEncoder.encode(adminSenha);
                Usuario dona = new Usuario(adminNome, adminEmail, senhaCriptografada, "ADMIN");
                usuarioRepository.save(dona);
            }
        };
    }
}