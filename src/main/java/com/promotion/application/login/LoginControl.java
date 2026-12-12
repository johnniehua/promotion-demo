package com.promotion.application.login;

import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.promotion.application.DTOs.BenutzerDTO;
import com.promotion.application.backend.Services.BenutzerService;
import com.vaadin.flow.server.VaadinSession;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LoginControl {

    private final BenutzerService benutzerService;

    public boolean login(String benutzernameOrEmail, String passwort) {
        try {
            BenutzerDTO benutzer = benutzerService.login(benutzernameOrEmail, passwort);

            // VaadinSession speichern
            VaadinSession.getCurrent().setAttribute("userId", benutzer.getId());
            VaadinSession.getCurrent().setAttribute("email", benutzer.getEmail());
            VaadinSession.getCurrent().setAttribute("user", benutzer.getUsername());
            VaadinSession.getCurrent().setAttribute("role", benutzer.getRole());

            // Spring Security informieren
            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(
                            benutzer.getUsername(),
                            null,
                            List.of(new SimpleGrantedAuthority("ROLE_" + benutzer.getRole()))
                    );

            SecurityContextHolder.getContext().setAuthentication(auth);

            return true;
        } catch (RuntimeException e) {
            return false;
        }
    }
}
