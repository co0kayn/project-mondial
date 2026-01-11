package com.mondial2030.model;

import jakarta.persistence.*;

@Entity
@Table(name = "stades")
public class Stade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nom")
    private String nom;

    @Column(name = "ville")
    private String ville;

    @Column(name = "pays")
    private String pays;

    @Column(name = "capacite_totale")
    private Integer capaciteTotale;

    public Stade() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getPays() {
        return pays;
    }

    public void setPays(String pays) {
        this.pays = pays;
    }

    public Integer getCapaciteTotale() {
        return capaciteTotale;
    }

    public void setCapaciteTotale(Integer capaciteTotale) {
        this.capaciteTotale = capaciteTotale;
    }

    @Override
    public String toString() {
        String capacity = capaciteTotale != null ? String.format("%,d", capaciteTotale) : "N/A";
        return nom + " - " + ville + " (" + capacity + " seats)";
    }
}