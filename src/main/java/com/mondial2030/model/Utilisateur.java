package com.mondial2030.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "utilisateurs")
public class Utilisateur {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String uuid;

    @Column(unique = true, nullable = false)
    private String email;

    private String motDePasseHash;
    private String nom;
    private String prenom;
    private LocalDate dateNaissance;
    
    private String nationalite;
    private String numeroTelephone;
    private String adresse;
    private String ville;
    private String pays;

    @Enumerated(EnumType.STRING)
    private RoleUtilisateur role;

    @Column(name = "date_inscription")
    private LocalDateTime dateInscription;

    @PrePersist
    protected void onCreate() {
        dateInscription = LocalDateTime.now();
    }
}