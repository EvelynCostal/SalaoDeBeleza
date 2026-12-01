package com.Cosmo.salaoBeleza.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Cosmo.salaoBeleza.model.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByPerfil(String perfil);
    List<Usuario> findByPerfil(String perfil);
}