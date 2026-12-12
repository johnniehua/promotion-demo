package com.promotion.application.DTOs.RegisterDTOs;

import com.promotion.application.DTOs.AdresseDTO;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class UnternehmenRegistrierungDTO extends BasisRegistrierungDTO {
    
    @NotBlank(message = "Firmenname fehlt")
    private String firmenname;

    @NotBlank(message = "Branche fehlt")
    private String branche;

    @NotBlank(message = "Telefonnummer fehlt")
    private String telefonnummer;

    @Valid
    @NotNull(message = "Adresse fehlt")
    private AdresseDTO adresse;
}
