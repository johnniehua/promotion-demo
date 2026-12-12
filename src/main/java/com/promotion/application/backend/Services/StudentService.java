package com.promotion.application.backend.Services;

import java.util.List;

import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import com.promotion.application.DTOs.AdresseDTO;
import com.promotion.application.DTOs.StudentDTO;
import com.promotion.application.backend.Entities.Student;
import com.promotion.application.backend.Repositories.StudentRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class StudentService {
    private final StudentRepository studentRepository;
    private final MapperService mapperService;
    private final AdressenService adressenService; // Neu

    public List<StudentDTO> findAll() {
        return studentRepository.findAll().stream()
                .map(mapperService::convertStudentToDTO)
                .toList();
    }

    @Transactional
    public StudentDTO create(StudentDTO dto) {
        Student entity = new Student();
        mapperService.updateStudentFromDTO(dto, entity);

        if (dto.getAdresse() != null) {
            entity.setAdresse(adressenService.findOrCreate(dto.getAdresse()));
        }

        return mapperService.convertStudentToDTO(studentRepository.save(entity));
    }

    public StudentDTO getById(Long id) {
        return studentRepository.findById(id)
                .map(mapperService::convertStudentToDTO)
                .orElse(null);
    }

    public void deleteById(Long id) {
        studentRepository.deleteById(id);
    }

    @Transactional
    public StudentDTO update(StudentDTO dto) {
        Student entity = studentRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Student nicht gefunden"));

        // Basisdaten updaten (ohne Adresse)
        mapperService.updateStudentFromDTO(dto, entity);

        // Adresse sicher austauschen
        if (dto.getAdresse() != null) {
            entity.setAdresse(adressenService.findOrCreate(dto.getAdresse()));
        }

        return mapperService.convertStudentToDTO(studentRepository.save(entity));
    }

    public AdresseDTO getAdresseByStudentId(Long id) {
        return studentRepository.findById(id)
                .map(s -> mapperService.convertToAdresseDTO(s.getAdresse()))
                .orElse(null);
    }
}