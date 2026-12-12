package com.promotion.application.backend.Services;

import com.promotion.application.DTOs.RegisterDTOs.StudentRegistrierungDTO;
import com.promotion.application.DTOs.RegisterDTOs.UnternehmenRegistrierungDTO;
import com.promotion.application.DTOs.StudentDTO;
import com.promotion.application.DTOs.UnternehmenDTO;
import com.promotion.application.backend.Entities.Student;
import com.promotion.application.backend.Entities.Unternehmen;
import com.promotion.application.backend.Repositories.BenutzerRepository;
import com.promotion.application.backend.Repositories.StudentRepository;
import com.promotion.application.backend.Repositories.UnternehmenRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RegistrierungService {

    private final StudentRepository studentRepository;
    private final UnternehmenRepository unternehmenRepository;
    private final BenutzerRepository benutzerRepository;
    private final MapperService mapperService;
    private final AdressenService adressenService;

    public static class RegistrationException extends RuntimeException {
        public RegistrationException(String message) { super(message); }
    }

    @Transactional
    public StudentDTO registerStudent(StudentRegistrierungDTO registerDto) {
        checkUserExists(registerDto.getEmail(), registerDto.getBenutzername());

        Student entity = mapperService.createStudentEntityFromRegistration(registerDto);

        // Adresse deduplizieren
        if (registerDto.getAdresse() != null) {
            entity.setAdresse(adressenService.findOrCreate(registerDto.getAdresse()));
        }

        Student saved = studentRepository.save(entity);
        return mapperService.convertStudentToDTO(saved);
    }

    @Transactional
    public UnternehmenDTO registerUnternehmen(UnternehmenRegistrierungDTO registerDto) {
        checkUserExists(registerDto.getEmail(), registerDto.getBenutzername());

        Unternehmen entity = mapperService.createUnternehmenEntityFromRegistration(registerDto);

        // Adresse deduplizieren
        if (registerDto.getAdresse() != null) {
            entity.setAdresse(adressenService.findOrCreate(registerDto.getAdresse()));
        }

        Unternehmen saved = unternehmenRepository.save(entity);
        return mapperService.convertToUnternehmenDTO(saved);
    }

    private void checkUserExists(String email, String username) {
        if (benutzerRepository.existsByEmail(email)) {
            throw new RegistrationException("EMAIL_ALREADY_EXISTS");
        }
        if (benutzerRepository.findByBenutzername(username).isPresent()) {
            throw new RegistrationException("USERNAME_ALREADY_EXISTS");
        }
    }

    public boolean isEmailTaken(String email) {
        return benutzerRepository.existsByEmail(email);
    }

    public boolean isUsernameTaken(String username) {
        return benutzerRepository.findByBenutzername(username).isPresent();
    }
}