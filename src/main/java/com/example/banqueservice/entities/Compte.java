package com.example.banqueservice.entities;

import com.example.banqueservice.enums.TypeCompte;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Compte bancaire (une ligne de la table COMPTE).
 * <p>
 * Correction de l'énoncé : {@code java.util.Date + @Temporal} remplacé par {@link LocalDate}
 * (API moderne, @Temporal est déprécié dans Hibernate 7 et inutile avec java.time).
 */
@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Compte {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private double solde;

    private LocalDate dateCreation;

    @Enumerated(EnumType.STRING)
    private TypeCompte type;
}
