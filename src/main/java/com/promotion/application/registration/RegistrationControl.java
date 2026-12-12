package com.promotion.application.registration;

import com.promotion.application.DTOs.RegisterDTOs.StudentRegistrierungDTO;
import com.promotion.application.DTOs.RegisterDTOs.UnternehmenRegistrierungDTO;
import com.promotion.application.backend.Services.RegistrierungService;
import com.promotion.application.registration.RegistrationResult.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class RegistrationControl {

    private final RegistrierungService registrierungService;

    public RegistrationResult checkUserValidity(String email) {
        if (registrierungService.isEmailTaken(email)) {
            return new RegistrationEmailAlreadyRegistered();
        }
        return new RegistrationSuccess();
    }

    public RegistrationResult checkUserNameAvailability(String username) {
        if (registrierungService.isUsernameTaken(username)) {
            return new RegistrationUsernameAlreadyRegistered();
        }
        return new RegistrationSuccess();
    }

    public RegistrationResult registerStudent(StudentRegistrierungDTO studentDTO) {
        try {
            registrierungService.registerStudent(studentDTO);
            return new RegistrationSuccess();
        } catch (RegistrierungService.RegistrationException e) {
            // Spezifische Fehler behandeln
            if ("EMAIL_ALREADY_EXISTS".equals(e.getMessage())) {
                return new RegistrationEmailAlreadyRegistered();
            }
            if ("USERNAME_ALREADY_EXISTS".equals(e.getMessage())) {
                return new RegistrationUsernameAlreadyRegistered();
            }
            return new RegistrationFailure(Collections.singletonList(e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return new RegistrationFailure(Collections.singletonList("Systemfehler: " + e.getMessage()));
        }
    }

    public RegistrationResult registerUnternehmen(UnternehmenRegistrierungDTO unternehmenDTO) {
        try {
            registrierungService.registerUnternehmen(unternehmenDTO);
            return new RegistrationSuccess();
        } catch (RegistrierungService.RegistrationException e) {
            if ("EMAIL_ALREADY_EXISTS".equals(e.getMessage())) {
                return new RegistrationEmailAlreadyRegistered();
            }
            if ("USERNAME_ALREADY_EXISTS".equals(e.getMessage())) {
                return new RegistrationUsernameAlreadyRegistered();
            }
            return new RegistrationFailure(Collections.singletonList(e.getMessage()));
        } catch (Exception e) {
            e.printStackTrace();
            return new RegistrationFailure(Collections.singletonList("Systemfehler: " + e.getMessage()));
        }
    }
}