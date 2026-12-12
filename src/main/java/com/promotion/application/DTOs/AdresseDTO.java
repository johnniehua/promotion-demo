package com.promotion.application.DTOs;

import lombok.Data;

@Data
public class AdresseDTO {
    private Long id;
    private String strasse;
    private String stadt;
    private String plz;
    private String hausnummer;
}
