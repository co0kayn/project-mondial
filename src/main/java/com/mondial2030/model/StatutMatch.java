package com.mondial2030.model;

public enum StatutMatch {
    PREVU("Prévu"),
    EN_COURS("En cours"),
    TERMINE("Terminé"),
    ANNULE("Annulé"),
    REPORTÉ("Reporté");
    
    private final String displayName;
    
    StatutMatch(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    @Override
    public String toString() {
        return displayName;
    }
}