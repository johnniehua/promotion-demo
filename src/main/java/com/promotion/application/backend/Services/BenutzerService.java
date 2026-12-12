package com.promotion.application.backend.Services;

import java.util.List;

import org.springframework.stereotype.Service;

import com.promotion.application.DTOs.BenutzerDTO;
import com.promotion.application.backend.Entities.Benutzer;
import com.promotion.application.backend.Repositories.BenutzerRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BenutzerService {

    private final BenutzerRepository benutzerRepository;
    private final MapperService mapperService;

    public List<BenutzerDTO> findAll() {
        return benutzerRepository.findAll().stream()
                .map(mapperService::convertBenutzerToDTO)
                .toList();
    }

    public BenutzerDTO login(String usernameOrEmail, String passwort) {
        Benutzer benutzer;
        if (usernameOrEmail.contains("@")) {
            benutzer = benutzerRepository.findByEmail(usernameOrEmail)
                    .orElseThrow(() -> new RuntimeException("Benutzer nicht gefunden."));
        } else {
            benutzer = benutzerRepository.findByBenutzername(usernameOrEmail)
                    .orElseThrow(() -> new RuntimeException("Benutzer nicht gefunden."));
        }

        // Hinweis: Hier sollte eigentlich ein PasswordEncoder verwendet werden!
        if (!benutzer.getPasswort().equals(passwort)) {
            throw new RuntimeException("Ungültiges Passwort.");
        }

        return mapperService.convertBenutzerToDTO(benutzer);
    }

    public BenutzerDTO getByEmail(String email) {
        return benutzerRepository.findByEmail(email)
                .map(mapperService::convertBenutzerToDTO)
                .orElseThrow(() -> new RuntimeException("Benutzer nicht gefunden."));
    }

    public BenutzerDTO getByBenutzername(String benutzername) {
        return benutzerRepository.findByBenutzername(benutzername)
                .map(mapperService::convertBenutzerToDTO)
                .orElseThrow(() -> new RuntimeException("Benutzer nicht gefunden."));
    }

    public void deleteById(Long id) {
        benutzerRepository.deleteById(id);
    }

    public BenutzerDTO update(BenutzerDTO dto) {
        Benutzer entity = benutzerRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Benutzer nicht gefunden"));

        mapperService.updateBenutzerFromDTO(dto, entity);

        return mapperService.convertBenutzerToDTO(benutzerRepository.save(entity));
    }
}