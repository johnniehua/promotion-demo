package com.promotion.application.DTOs;

import lombok.Data;

@Data
public class BenutzerDTO {
    private Long id;
    private String username;
    private String email;
    private String role;
}
