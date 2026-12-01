package com.example.banqueservice.entities;

import com.example.banqueservice.enums.TypeTransaction;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Opération financière (dépôt ou retrait) liée à un compte.
 * <p>
 * Correction : la table est nommée {@code transactions} et la colonne {@code date_transaction}
 * car TRANSACTION et DATE sont des mots réservés SQL (risque d'erreur au CREATE TABLE).
 */
@Entity
@Table(name = "transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private double montant;

    @Column(name = "date_transaction")
    private LocalDate date;

    @Enumerated(EnumType.STRING)
    private TypeTransaction type;

    /** ManyToOne est EAGER par défaut : le compte est chargé avec la transaction. */
    @ManyToOne(optional = false)
    @JoinColumn(name = "compte_id")
    private Compte compte;
}
