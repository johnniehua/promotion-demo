package com.promotion.application.DTOs;

public enum Fachbereich {
    FB_01("Angewandte Naturwissenschaften"),
    FB_02("Informatik"),
    FB_03("Ingenieurwissenschaften und Kommunikation"),
    FB_04("Sozialpolitik und Soziale Sicherung"),
    FB_05("Wirtschaftswissenschaften");

    private final String displayName;

    Fachbereich(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }

    public String getCode() {
        return this.name();
    }

    public static Fachbereich fromString(String studiengang) {
        for (Fachbereich fb : Fachbereich.values()) {
            if (fb.toString().equalsIgnoreCase(studiengang) || fb.name().equalsIgnoreCase(studiengang)) {
                return fb;
            }
        }
        throw new IllegalArgumentException("Unbekannter Studiengang: " + studiengang);
    }
}