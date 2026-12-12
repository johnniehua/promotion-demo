package com.promotion.application.backend.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.promotion.application.backend.Entities.Benutzer;

import java.util.Optional;

@Repository
public interface BenutzerRepository extends JpaRepository<Benutzer, Long> {
    Optional<Benutzer> findByEmail(String email);
    boolean existsByEmail(String email);
    Optional<Benutzer> findByBenutzername(String benutzername);
}
