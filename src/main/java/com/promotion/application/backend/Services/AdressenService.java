package com.promotion.application.backend.Services;

import java.util.List;
import java.util.Optional;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import com.promotion.application.DTOs.AdresseDTO;
import com.promotion.application.backend.Entities.Adressen;
import com.promotion.application.backend.Repositories.AdressenRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdressenService {

    private final AdressenRepository adressenRepository;
    private final MapperService mapperService;

    /**
     * Kern-Methode zur Vermeidung von Duplikaten.
     * Prüft, ob Adresse existiert. Wenn ja -> Rückgabe der DB-Entity.
     * Wenn nein -> Neu erstellen und speichern.
     * Nur im gleichen Package verfügbar, da Rückgabe ein Entity ist
     */
    @Transactional
    Adressen findOrCreate(AdresseDTO dto) {
        if (dto == null) return null;
        String strasse = dto.getStrasse();
        String hausnummer = dto.getHausnummer();
        String plz = dto.getPlz();
        String stadt = dto.getStadt();
        return adressenRepository
                .findByStrasseAndHausnummerAndPlzAndStadt(strasse, hausnummer, plz, stadt)
                .orElseGet(() -> {
                    Adressen neu = new Adressen();
                    mapperService.updateAdresseFromDTO(dto, neu);
                    return adressenRepository.save(neu);
                });
    }


    @Transactional
    public AdresseDTO create(AdresseDTO dto) {
        Adressen entity = findOrCreate(dto);
        return mapperService.convertToAdresseDTO(entity);
    }

    public AdresseDTO getById(Long id) {
        return adressenRepository.findById(id)
                .map(mapperService::convertToAdresseDTO)
                .orElse(null);
    }

    // Update bei geteilten Adressen ist kritisch.
    // Wir ändern hier nicht die Werte der Entity (da sonst alle Nutzer umziehen würden),
    // sondern geben idealerweise eine neue ID zurück.
    // Für CRUD-Operationen auf reine Adressen lassen wir es hier aber simpel.
    @Transactional
    public AdresseDTO update(AdresseDTO dto) {
        // Hier nutzen wir findOrCreate, um sicherzustellen, dass wir auf eine gültige (ggf. neue) Adresse wechseln
        Adressen entity = findOrCreate(dto);
        return mapperService.convertToAdresseDTO(entity);
    }

    public List<AdresseDTO> findAll() {
        return adressenRepository.findAll().stream()
                .map(mapperService::convertToAdresseDTO)
                .toList();
    }

    public void deleteById(Long id) {
        adressenRepository.deleteById(id);
    }
}