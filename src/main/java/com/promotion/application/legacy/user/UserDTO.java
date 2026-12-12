package com.promotion.application.legacy.user;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class UserDTO {

    // Die Drei Attribute sind relevant um sich Erfolgreich registrieren
    private String username;
    private String email;
    private String password;
    private Occupation zugehoerigkeit;

    public UserDTO() {}

}