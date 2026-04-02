package com.svalero.cinemas.repository;

import com.svalero.cinemas.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // Busca a un usuario por su nombre (para el login)
    Optional<User> findByUsername(String username);

    // Comprueba si el nombre ya existe
    Boolean existsByUsername(String username);
}
