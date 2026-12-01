package com.example.banqueservice.dto;

import com.example.banqueservice.enums.TypeTransaction;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Données reçues par la mutation addTransaction (input TransactionRequest du schéma). */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionRequest {
    private Long compteId;
    private Double montant;
    private String date;
    private TypeTransaction type;
}
