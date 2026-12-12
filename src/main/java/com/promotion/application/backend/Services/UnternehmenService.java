package com.promotion.application.backend.Services;

import java.util.List;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import com.promotion.application.DTOs.AdresseDTO;
import com.promotion.application.DTOs.StelleDTO;
import com.promotion.application.DTOs.UnternehmenDTO;
import com.promotion.application.backend.Entities.Unternehmen;
import com.promotion.application.backend.Repositories.UnternehmenRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UnternehmenService {
    private final UnternehmenRepository unternehmenRepository;
    private final MapperService mapperService;
    private final AdressenService adressenService; // Neu

    @Transactional
    public List<UnternehmenDTO> findAll() {
        return unternehmenRepository.findAll().stream()
                .map(mapperService::convertToUnternehmenDTO)
                .toList();
    }

    @Transactional
    public UnternehmenDTO create(UnternehmenDTO dto) {
        Unternehmen entity = new Unternehmen();
        mapperService.updateUnternehmenFromDTO(dto, entity);

        // Adresse behandeln
        if (dto.getAdresse() != null) {
            entity.setAdresse(adressenService.findOrCreate(dto.getAdresse()));
        }

        Unternehmen saved = unternehmenRepository.save(entity);
        return mapperService.convertToUnternehmenDTO(saved);
    }

    public UnternehmenDTO getById(Long id) {
        return unternehmenRepository.findById(id)
                .map(mapperService::convertToUnternehmenDTO)
                .orElse(null);
    }

    public void deleteById(Long id) {
        unternehmenRepository.deleteById(id);
    }

    @Transactional
    public UnternehmenDTO update(UnternehmenDTO dto) {
        Unternehmen entity = unternehmenRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Unternehmen nicht gefunden"));

        mapperService.updateUnternehmenFromDTO(dto, entity);

        // Adresse sicher austauschen
        if (dto.getAdresse() != null) {
            entity.setAdresse(adressenService.findOrCreate(dto.getAdresse()));
        }

        Unternehmen saved = unternehmenRepository.save(entity);
        return mapperService.convertToUnternehmenDTO(saved);
    }

    public AdresseDTO getAdresseByUnternehmensId(Long id) {
        return unternehmenRepository.findById(id)
                .map(u -> mapperService.convertToAdresseDTO(u.getAdresse()))
                .orElse(null);
    }

    public List<StelleDTO> getStellenByUnternehmensId(Long id) {
        return unternehmenRepository.findById(id)
                .map(u -> u.getStellen().stream()
                        .map(mapperService::convertStelleToDTO)
                        .toList())
                .orElse(null);
    }
}