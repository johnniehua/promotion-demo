package com.promotion.application.backend.Entities;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "unternehmen")
public class Unternehmen extends Benutzer {

    @NotBlank
    private String firmenname; // Firmenname (Beschreibung)

    @NotBlank
    private String branche;

    @NotBlank
    private String telefonnummer;

    @OneToMany(mappedBy = "unternehmen", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Stelle> stellen = new HashSet<>();

    @NotNull
    @ManyToOne
    @JoinColumn(name = "adresse_id")
    private Adressen adresse;

}
