package com.promotion.application.DTOs;

import lombok.Data;
@Data
public class UnternehmenDTO {
    private Long id;
    private String benutzername;
    private String email;
    private String rolle;
    private String branche;
    private String firmenname;
    private String telefonnummer;
    private AdresseDTO adresse;
}
