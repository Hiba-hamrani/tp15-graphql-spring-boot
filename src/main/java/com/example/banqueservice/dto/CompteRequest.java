package com.example.banqueservice.dto;

import com.example.banqueservice.enums.TypeCompte;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Données reçues par la mutation saveCompte (input CompteRequest du schéma).
 * La date reste une chaîne ici ; elle est convertie dans le service
 * (formats acceptés : 2024-11-18 et 2024/11/18).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CompteRequest {
    private Double solde;
    private String dateCreation;
    private TypeCompte type;
}
