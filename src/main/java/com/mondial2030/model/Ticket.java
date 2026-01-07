package com.mondial2030.model;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Data
public class Ticket {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String codeUnique;

    private BigDecimal prix;
    
    @ManyToOne
    @JoinColumn(name = "match_id")
    private Match match;
    
    @ManyToOne
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur proprietaire;
    
    @ManyToOne
    @JoinColumn(name = "zone_id")
    private ZoneStade zone;

    @Enumerated(EnumType.STRING)
    private StatutTicket statut;
    
    private LocalDateTime dateCreation;

    @Version
    private Integer version;
}