package com.mondial2030.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Data
public class Stade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nom;
    private String ville;
    private String pays;
    private Integer capaciteTotale;
    
    @OneToMany(mappedBy = "stade")
    @JsonIgnore
    private List<ZoneStade> zones;
}