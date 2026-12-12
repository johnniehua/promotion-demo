package com.promotion.application.DTOs.RegisterDTOs;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BasisRegistrierungDTO {
    @NotBlank(message = "Benutzername fehlt")
    private String benutzername;

    @NotBlank(message = "E-Mail ist Pflicht")
    @Email(message = "Bitte eine gültige E-Mail eingeben")
    private String email;

    @NotBlank(message = "Passwort fehlt")
    @Size(min = 6, message = "Passwort muss mind. 6 Zeichen haben")
    private String passwort;

}
