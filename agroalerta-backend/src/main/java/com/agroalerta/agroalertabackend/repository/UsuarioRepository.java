package com.agroalerta.agroalertabackend.repository;

import com.agroalerta.agroalertabackend.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {
    Optional<Usuario> findByUsuarioAndPassword(String usuario, String password);
    boolean existsByUsuario(String usuario);
}