package com.promotion.application.backend.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.promotion.application.backend.Entities.Adressen;

import java.util.Optional;

@Repository
public interface AdressenRepository extends JpaRepository<Adressen, Long> {
    Optional<Adressen> findByStrasseAndHausnummerAndPlzAndStadt(
            String strasse, String hausnummer, String plz, String stadt);
}


