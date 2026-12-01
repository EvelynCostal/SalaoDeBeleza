package com.Cosmo.salaoBeleza.controller;

import com.Cosmo.salaoBeleza.model.Usuario;
import com.Cosmo.salaoBeleza.repository.UsuarioRepository;
import com.Cosmo.salaoBeleza.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(UsuarioRepository usuarioRepository,
                          PasswordEncoder passwordEncoder,
                          JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public record LoginRequest(String email, String senha) {}

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        if (request.email() == null || request.senha() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("erro", "E-mail e senha são obrigatórios."));
        }

        Usuario usuario = usuarioRepository.findByEmail(request.email().trim().toLowerCase())
                .orElse(null);

        if (usuario == null || !usuario.isAtivo()
                || !passwordEncoder.matches(request.senha(), usuario.getSenha())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("erro", "Credenciais inválidas."));
        }

        String token = jwtService.gerarToken(usuario.getEmail(), usuario.getPerfil());

        return ResponseEntity.ok(Map.of(
                "token", token,
                "nome", usuario.getNome(),
                "email", usuario.getEmail(),
                "perfil", usuario.getPerfil()
        ));
    }
}