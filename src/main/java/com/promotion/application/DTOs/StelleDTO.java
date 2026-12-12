package com.promotion.application.DTOs;

import jakarta.persistence.CascadeType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Data
public class StelleDTO {

    private Long id;

    private String bezeichnung;

    private String beschreibung;

    private String anforderungen;

    private String arbeitszeit;

    private Double gehalt;

    private UnternehmenDTO unternehmen;

    private String unternehmenName; // Name des Unternehmens
    private String stadt;
    private String strasse;
    private String hausnummer;
    private String Plz;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "adresse_id")
    private AdresseDTO adresse;
    // Getter & Setter
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBezeichnung() { return bezeichnung; }
    public void setBezeichnung(String bezeichnung) { this.bezeichnung = bezeichnung; }

    public String getArbeitszeit() { return arbeitszeit; }
    public void setArbeitszeit(String arbeitszeit) { this.arbeitszeit = arbeitszeit; }

    public Double getGehalt() { return gehalt; }
    public void setGehalt(Double gehalt) { this.gehalt = gehalt; }

    public String getUnternehmenName() { return unternehmenName; }
    public void setUnternehmenName(String unternehmenName) { this.unternehmenName = unternehmenName; }

    public String getStadt() { return stadt; }
    public void setStadt(String stadt) { this.stadt = stadt; }

    public String getStrasse() { return strasse; }
    public void setStrasse(String strasse) { this.strasse = strasse; }

    public String getHausnummer() { return hausnummer; }
    public void setHausnummer(String hausnummer) { this.hausnummer = hausnummer; }

    public String getPlz() { return Plz; }
    public void setPlz(String Plz) { this.Plz = Plz; }
}