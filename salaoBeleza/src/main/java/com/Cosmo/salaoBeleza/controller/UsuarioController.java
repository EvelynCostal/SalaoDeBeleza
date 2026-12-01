package com.Cosmo.salaoBeleza.controller;

import com.Cosmo.salaoBeleza.model.Usuario;
import com.Cosmo.salaoBeleza.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioController(UsuarioRepository usuarioRepository,
                             PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public record CriarFuncionariaRequest(String nome, String email, String senha) {}

    public record UsuarioResumo(Long id, String nome, String email, String perfil, boolean ativo) {
        static UsuarioResumo from(Usuario u) {
            return new UsuarioResumo(u.getId(), u.getNome(), u.getEmail(), u.getPerfil(), u.isAtivo());
        }
    }

    @GetMapping
    public List<UsuarioResumo> listarEquipe() {
        return usuarioRepository.findAll().stream()
                .map(UsuarioResumo::from)
                .toList();
    }

    @PostMapping
    public ResponseEntity<?> cadastrarFuncionaria(@RequestBody CriarFuncionariaRequest request) {
        if (request.nome() == null || request.nome().isBlank()
                || request.email() == null || request.email().isBlank()
                || request.senha() == null || request.senha().length() < 6) {
            return ResponseEntity.badRequest()
                    .body(Map.of("erro", "Informe nome, e-mail e senha (mínimo 6 caracteres)."));
        }

        String emailNormalizado = request.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmail(emailNormalizado)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(Map.of("erro", "Já existe um usuário com este e-mail."));
        }

        Usuario novaFuncionaria = new Usuario(
                request.nome().trim(),
                emailNormalizado,
                passwordEncoder.encode(request.senha()),
                "FUNCIONARIA"
        );

        Usuario salva = usuarioRepository.save(novaFuncionaria);
        return ResponseEntity.status(HttpStatus.CREATED).body(UsuarioResumo.from(salva));
    }
}