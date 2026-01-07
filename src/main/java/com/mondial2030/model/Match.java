package com.mondial2030.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
@Table(name = "matchs")
public class Match {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(unique = true)
    private String codeMatch;
    
    private LocalDateTime dateHeure;
    
    @ManyToOne
    @JoinColumn(name = "stade_id")
    private Stade stade;
    
    private String equipeDomicile;
    private String equipeExterieur;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal prixBase;

    @Enumerated(EnumType.STRING)
    private StatutMatch statut;
}