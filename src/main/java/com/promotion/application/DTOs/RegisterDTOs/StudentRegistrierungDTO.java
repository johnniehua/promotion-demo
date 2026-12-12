package com.promotion.application.DTOs.RegisterDTOs;

import java.time.LocalDate;

import com.promotion.application.DTOs.AdresseDTO;

import com.promotion.application.DTOs.Fachbereich;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class StudentRegistrierungDTO extends BasisRegistrierungDTO {

    @NotBlank(message = "Matrikelnummer fehlt")
    private String matrikelnummer;

    @NotBlank(message = "Nachname fehlt")
    private String nachname;

    @NotBlank(message = "Vorname fehlt")
    private String vorname;

    @NotNull(message = "Geburtsdatum fehlt")
    private LocalDate geburtsdatum;

    @NotBlank(message = "Studiengang fehlt")
    private Fachbereich studiengang;

    @Valid
    @NotNull(message = "Adresse fehlt")
    private AdresseDTO adresse;
}
