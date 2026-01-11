package com.mondial2030.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "matchs")
public class Match {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code_match", unique = true)
    private String codeMatch;

    @Column(name = "date_heure")
    private LocalDateTime dateHeure;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "stade_id")
    private Stade stade;

    @Column(name = "equipe_domicile")
    private String equipeDomicile;

    @Column(name = "equipe_exterieur")
    private String equipeExterieur;

    @Column(name = "prix_base", precision = 10, scale = 2)
    private BigDecimal prixBase;

    @Column(name = "statut")
    @Enumerated(EnumType.STRING)
    private StatutMatch statut;

    public Match() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodeMatch() {
        return codeMatch;
    }

    public void setCodeMatch(String codeMatch) {
        this.codeMatch = codeMatch;
    }

    public LocalDateTime getDateHeure() {
        return dateHeure;
    }

    public void setDateHeure(LocalDateTime dateHeure) {
        this.dateHeure = dateHeure;
    }

    public Stade getStade() {
        return stade;
    }

    public void setStade(Stade stade) {
        this.stade = stade;
    }

    public String getEquipeDomicile() {
        return equipeDomicile;
    }

    public void setEquipeDomicile(String equipeDomicile) {
        this.equipeDomicile = equipeDomicile;
    }

    public String getEquipeExterieur() {
        return equipeExterieur;
    }

    public void setEquipeExterieur(String equipeExterieur) {
        this.equipeExterieur = equipeExterieur;
    }

    public BigDecimal getPrixBase() {
        return prixBase;
    }

    public void setPrixBase(BigDecimal prixBase) {
        this.prixBase = prixBase;
    }

    public StatutMatch getStatut() {
        return statut;
    }

    public void setStatut(StatutMatch statut) {
        this.statut = statut;
    }

    @Override
    public String toString() {
        String stadium = stade != null ? stade.getNom() : "No stadium";
        return equipeDomicile + " vs " + equipeExterieur + " (" + stadium + ")";
    }
}