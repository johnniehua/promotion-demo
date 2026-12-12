package com.promotion.application.backend.Services;

import java.util.List;

import com.promotion.application.DTOs.AdresseDTO;
import com.promotion.application.backend.Entities.Adressen;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import com.promotion.application.DTOs.StelleDTO;
import com.promotion.application.backend.Entities.Stelle;
import com.promotion.application.backend.Entities.Unternehmen;
import com.promotion.application.backend.Repositories.StelleRepository;
import com.promotion.application.backend.Repositories.UnternehmenRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StelleService {

    private final StelleRepository stelleRepository;
    private final UnternehmenRepository unternehmenRepository;
    private final MapperService mapperService;
    private final AdressenService adressenService; // Neu

    @Transactional
    public StelleDTO create(StelleDTO dto, Long unternehmenId) {
        Unternehmen unternehmen = unternehmenRepository.findById(unternehmenId)
                .orElseThrow(() -> new RuntimeException("Unternehmen nicht gefunden"));

        Stelle entity = new Stelle();
        entity.setUnternehmen(unternehmen);

        // Basisdaten mappen
        mapperService.updateStelleFromDTO(dto, entity);

        // Adresse via Service deduplizieren
        if (dto.getAdresse() != null) {
            entity.setAdresse(adressenService.findOrCreate(dto.getAdresse()));
        }

        return mapperService.convertStelleToDTO(stelleRepository.save(entity));
    }

    public StelleDTO getById(Long id) {
        return stelleRepository.findById(id)
                .map(mapperService::convertStelleToDTO)
                .orElseThrow(() -> new RuntimeException("Stelle nicht gefunden"));
    }

    public List<StelleDTO> findAll() {
        return stelleRepository.findAll().stream()
                .map(mapperService::convertStelleToDTO)
                .toList();
    }

    public void deleteById(Long id) {
        stelleRepository.deleteById(id);
    }

    public List<StelleDTO> findByUnternehmen(Long unternehmenId) {
        return stelleRepository.findByUnternehmen_Id(unternehmenId).stream()
                .map(mapperService::convertStelleToDTO)
                .toList();
    }

    @Transactional
    public StelleDTO update(StelleDTO dto) {
        Stelle entity = stelleRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Stelle nicht gefunden"));

        mapperService.updateStelleFromDTO(dto, entity);

        // Adresse sicher austauschen
        if (dto.getAdresse() != null) {
            entity.setAdresse(adressenService.findOrCreate(dto.getAdresse()));
        }

        return mapperService.convertStelleToDTO(stelleRepository.save(entity));
    }
}