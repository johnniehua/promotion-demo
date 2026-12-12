package com.promotion.application.backend.Services;

import java.util.List;

import com.promotion.application.backend.Entities.Stelle;
import com.promotion.application.backend.Entities.Student;
import com.promotion.application.backend.Repositories.StelleRepository;
import com.promotion.application.backend.Repositories.StudentRepository;
import org.springframework.stereotype.Service;

import com.promotion.application.DTOs.BewerbungDTO;
import com.promotion.application.DTOs.StelleDTO;
import com.promotion.application.DTOs.StudentDTO;
import com.promotion.application.backend.Entities.Bewerbung;

import com.promotion.application.backend.Repositories.BewerbungRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BewerbungService {
    private final BewerbungRepository bewerbungRepository;
    private final StudentRepository studentRepository;
    private final StelleRepository stelleRepository;
    private final MapperService mapperService;

    // Create via IDs (DTO hat meist nicht die nötigen Daten für den Input)
    public BewerbungDTO create(Long studentId, Long stelleId, String status) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student nicht gefunden"));
        Stelle stelle = stelleRepository.findById(stelleId)
                .orElseThrow(() -> new RuntimeException("Stelle nicht gefunden"));

        Bewerbung entity = new Bewerbung();
        entity.setStudent(student);
        entity.setStelle(stelle);
        entity.setStatus(status);

        return mapperService.convertBewerbungToDTO(bewerbungRepository.save(entity));
    }

    public BewerbungDTO getById(Long id) {
        return bewerbungRepository.findById(id)
                .map(mapperService::convertBewerbungToDTO)
                .orElse(null);
    }

    public List<BewerbungDTO> findAll() {
        return bewerbungRepository.findAll().stream()
                .map(mapperService::convertBewerbungToDTO)
                .toList();
    }

    public void deleteById(Long id) {
        bewerbungRepository.deleteById(id);
    }

    public BewerbungDTO updateStatus(Long id, String newStatus) {
        Bewerbung entity = bewerbungRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bewerbung nicht gefunden"));
        entity.setStatus(newStatus);
        return mapperService.convertBewerbungToDTO(bewerbungRepository.save(entity));
    }

    public StudentDTO getStudentByBewerbungId(Long id) {
        return bewerbungRepository.findById(id)
                .map(b -> mapperService.convertStudentToDTO(b.getStudent()))
                .orElse(null);
    }

    public StelleDTO getStelleByBewerbungId(Long id) {
        return bewerbungRepository.findById(id)
                .map(b -> mapperService.convertStelleToDTO(b.getStelle()))
                .orElse(null);
    }
}