package com.promotion.application.DTOs;

import lombok.Data;

import java.time.LocalDate;

@Data
public class StudentDTO {
    private Long id;
    private String benutzername;
    private String rolle;
    private String vorname;
    private String nachname;
    private String email;
    private LocalDate geburtsdatum;
    private String matrikelnummer;
    private Fachbereich fachbereich; // Studiengang
    private AdresseDTO adresse;
}
