package com.mondial2030.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Entity
@Data
public class ZoneStade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String nom;
    private Integer capacite;
    private BigDecimal prixBase;
    
    @ManyToOne
    @JoinColumn(name = "stade_id")
    private Stade stade;
}