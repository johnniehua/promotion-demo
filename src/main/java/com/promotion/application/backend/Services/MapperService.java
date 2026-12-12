package com.promotion.application.backend.Services;

import com.promotion.application.DTOs.RegisterDTOs.StudentRegistrierungDTO;
import com.promotion.application.DTOs.RegisterDTOs.UnternehmenRegistrierungDTO;
import org.springframework.stereotype.Service;

import com.promotion.application.DTOs.AdresseDTO;
import com.promotion.application.DTOs.BenutzerDTO;
import com.promotion.application.DTOs.BewerbungDTO;
import com.promotion.application.DTOs.Fachbereich;
import com.promotion.application.DTOs.StelleDTO;
import com.promotion.application.DTOs.StudentDTO;
import com.promotion.application.DTOs.UnternehmenDTO;
import com.promotion.application.backend.Entities.Adressen;
import com.promotion.application.backend.Entities.Benutzer;
import com.promotion.application.backend.Entities.Bewerbung;
import com.promotion.application.backend.Entities.Stelle;
import com.promotion.application.backend.Entities.Student;
import com.promotion.application.backend.Entities.Unternehmen;

@Service
public class MapperService {

    // --- ADRESSE ---
    public AdresseDTO convertToAdresseDTO(Adressen entity) {
        if (entity == null) return null;
        AdresseDTO dto = new AdresseDTO();
        dto.setId(entity.getId());
        dto.setStrasse(entity.getStrasse());
        dto.setHausnummer(entity.getHausnummer());
        dto.setStadt(entity.getStadt());
        dto.setPlz(entity.getPlz());
        return dto;
    }

    public void updateAdresseFromDTO(AdresseDTO dto, Adressen entity) {
        if (dto == null) return;
        entity.setStrasse(dto.getStrasse());
        entity.setHausnummer(dto.getHausnummer());
        entity.setPlz(dto.getPlz());
        entity.setStadt(dto.getStadt());
    }

    // --- UNTERNEHMEN ---
    public UnternehmenDTO convertToUnternehmenDTO(Unternehmen entity) {
        if (entity == null) return null;
        UnternehmenDTO dto = new UnternehmenDTO();
        dto.setId(entity.getId());
        dto.setBenutzername(entity.getBenutzername());
        dto.setEmail(entity.getEmail());
        dto.setRolle(entity.getRolle());
        dto.setBranche(entity.getBranche());
        dto.setFirmenname(entity.getFirmenname());
        dto.setTelefonnummer(entity.getTelefonnummer());
        dto.setAdresse(convertToAdresseDTO(entity.getAdresse()));
        return dto;
    }

    public void updateUnternehmenFromDTO(UnternehmenDTO dto, Unternehmen entity) {
        entity.setBenutzername(dto.getBenutzername());
        entity.setEmail(dto.getEmail());
        entity.setFirmenname(dto.getFirmenname());
        entity.setBranche(dto.getBranche());
        entity.setTelefonnummer(dto.getTelefonnummer());
    }

    // --- STELLE ---
    public StelleDTO convertStelleToDTO(Stelle stelle) {
        if (stelle == null) return null;
        StelleDTO dto = new StelleDTO();
        dto.setId(stelle.getId());
        dto.setBezeichnung(stelle.getBezeichnung());
        if (stelle.getUnternehmen() != null) {
            dto.setUnternehmenName(stelle.getUnternehmen().getFirmenname());
        }

        if (stelle.getAdresse() != null) {
            dto.setStadt(stelle.getAdresse().getStadt());
            dto.setPlz(stelle.getAdresse().getPlz());
            dto.setStrasse(stelle.getAdresse().getStrasse());
            dto.setHausnummer(stelle.getAdresse().getHausnummer());
            dto.setAdresse(convertToAdresseDTO(stelle.getAdresse()));
        }

        dto.setArbeitszeit(stelle.getArbeitszeit());
        dto.setGehalt(stelle.getGehalt());
        dto.setBeschreibung(stelle.getBeschreibung());
        dto.setAnforderungen(stelle.getAnforderungen());
        return dto;
    }

    public void updateStelleFromDTO(StelleDTO dto, Stelle entity) {
        entity.setBezeichnung(dto.getBezeichnung());
        entity.setBeschreibung(dto.getBeschreibung());
        entity.setAnforderungen(dto.getAnforderungen());
        entity.setArbeitszeit(dto.getArbeitszeit());
        entity.setGehalt(dto.getGehalt());
    }

    // --- STUDENT ---
    public StudentDTO convertStudentToDTO(Student entity) {
        if (entity == null) return null;
        StudentDTO dto = new StudentDTO();
        dto.setId(entity.getId());
        dto.setBenutzername(entity.getBenutzername());
        dto.setEmail(entity.getEmail());
        dto.setRolle(entity.getRolle());

        if (entity.getStudiengang() != null) {
            dto.setFachbereich(Fachbereich.fromString(entity.getStudiengang()));
        }

        dto.setVorname(entity.getVorname());
        dto.setNachname(entity.getNachname());
        dto.setMatrikelnummer(entity.getMatrikelnummer());
        dto.setGeburtsdatum(entity.getGeburtsdatum());

        dto.setAdresse(convertToAdresseDTO(entity.getAdresse()));
        return dto;
    }

    public void updateStudentFromDTO(StudentDTO dto, Student entity) {
        entity.setBenutzername(dto.getBenutzername());
        entity.setEmail(dto.getEmail());
        entity.setVorname(dto.getVorname());
        entity.setNachname(dto.getNachname());
        entity.setMatrikelnummer(dto.getMatrikelnummer());
        entity.setGeburtsdatum(dto.getGeburtsdatum());

        if (dto.getFachbereich() != null) {
            entity.setStudiengang(dto.getFachbereich().toString());
        }
    }

    // --- BEWERBUNG ---
    public BewerbungDTO convertBewerbungToDTO(Bewerbung entity) {
        if (entity == null) return null;
        BewerbungDTO dto = new BewerbungDTO();
        dto.setId(entity.getId());
        dto.setStatus(entity.getStatus());
        dto.setStudent(convertStudentToDTO(entity.getStudent()));
        dto.setStelle(convertStelleToDTO(entity.getStelle()));
        return dto;
    }

    // --- BENUTZER ---
    public BenutzerDTO convertBenutzerToDTO(Benutzer entity) {
        if (entity == null) return null;
        BenutzerDTO dto = new BenutzerDTO();
        dto.setId(entity.getId());
        dto.setUsername(entity.getBenutzername());
        dto.setEmail(entity.getEmail());
        dto.setRole(entity.getRolle());
        return dto;
    }

    public void updateBenutzerFromDTO(BenutzerDTO dto, Benutzer entity) {
        entity.setBenutzername(dto.getUsername());
        entity.setEmail(dto.getEmail());
    }

    public Student createStudentEntityFromRegistration(StudentRegistrierungDTO dto) {
        Student entity = new Student();
        entity.setBenutzername(dto.getBenutzername());
        entity.setEmail(dto.getEmail());
        entity.setPasswort(dto.getPasswort());
        entity.setRolle("STUDENT");

        entity.setVorname(dto.getVorname());
        entity.setNachname(dto.getNachname());
        entity.setMatrikelnummer(dto.getMatrikelnummer());
        entity.setGeburtsdatum(dto.getGeburtsdatum());

        if (dto.getStudiengang() != null) {
            entity.setStudiengang(dto.getStudiengang().toString());
        }
        return entity;
    }

    public Unternehmen createUnternehmenEntityFromRegistration(UnternehmenRegistrierungDTO dto) {
        Unternehmen entity = new Unternehmen();
        entity.setBenutzername(dto.getBenutzername());
        entity.setEmail(dto.getEmail());
        entity.setPasswort(dto.getPasswort());
        entity.setRolle("UNTERNEHMEN");

        entity.setFirmenname(dto.getFirmenname());
        entity.setBranche(dto.getBranche());
        entity.setTelefonnummer(dto.getTelefonnummer());
        return entity;
    }
}