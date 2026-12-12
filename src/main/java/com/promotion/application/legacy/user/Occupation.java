package com.promotion.application.legacy.user;

public enum Occupation {
    STUDENT("Student"),
    UNTERNEHMEN("Unternehmen");

    private final String displayName;

    Occupation(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
