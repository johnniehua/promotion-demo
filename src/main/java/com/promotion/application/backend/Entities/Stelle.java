package com.promotion.application.backend.Entities;

import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@Entity
@Table(name = "stelle")
public class Stelle {
    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String bezeichnung; // Stellenbezeichnung

    @NotBlank
    private String beschreibung; // Stellenbeschreibung

    @NotBlank
    private String anforderungen; // Anforderungen an den Bewerber

    @NotBlank
    private String arbeitszeit; // z.B. Vollzeit, Teilzeit

    @NotNull
    private Double gehalt;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "unternehmen_id")
    private Unternehmen unternehmen;

    @NotNull
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "adresse_id")
    private Adressen adresse;

    @OneToMany(mappedBy = "stelle", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<Bewerbung> bewerbungen = new HashSet<>();
}
