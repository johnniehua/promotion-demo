package com.promotion.application.registration.RegistrationResult;

import java.util.List;

public class RegistrationFailure implements RegistrationResult {
    private final List<String> errors;

    public RegistrationFailure(List<String> errors) {
        if (errors == null || errors.isEmpty()) {
            throw new IllegalArgumentException("Fehler müssen für ein Fehlschlag-Ergebnis bereitgestellt werden.");
        }
        this.errors = List.copyOf(errors);
    }

    public List<String> getErrors() {
        return errors;
    }

    @Override
    public String toString() {
        return errors.toString();
    }
}
