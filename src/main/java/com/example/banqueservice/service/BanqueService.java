package com.example.banqueservice.service;

import com.example.banqueservice.dto.CompteRequest;
import com.example.banqueservice.dto.TransactionRequest;
import com.example.banqueservice.entities.Compte;
import com.example.banqueservice.entities.Transaction;
import com.example.banqueservice.enums.TypeTransaction;
import com.example.banqueservice.exceptions.CompteNotFoundException;
import com.example.banqueservice.repositories.CompteRepository;
import com.example.banqueservice.repositories.TransactionRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Logique métier : création de comptes et opérations (dépôt / retrait).
 * <p>
 * Ajout par rapport à l'énoncé : addTransaction met à jour le solde du compte
 * dans la même transaction SQL (@Transactional) → "solde calculé à partir des transactions".
 */
@Service
@AllArgsConstructor
public class BanqueService {

    private final CompteRepository compteRepository;
    private final TransactionRepository transactionRepository;

    public Compte getCompte(Long id) {
        return compteRepository.findById(id).orElseThrow(() -> new CompteNotFoundException(id));
    }

    @Transactional
    public Compte saveCompte(CompteRequest request) {
        if (request.getType() == null) {
            throw new IllegalArgumentException("Le type du compte est obligatoire (COURANT ou EPARGNE)");
        }
        double solde = request.getSolde() == null ? 0 : request.getSolde();
        if (solde < 0) {
            throw new IllegalArgumentException("Le solde initial ne peut pas être négatif");
        }
        Compte compte = new Compte(null, solde, parseDate(request.getDateCreation()), request.getType());
        return compteRepository.save(compte);
    }

    @Transactional
    public Transaction addTransaction(TransactionRequest request) {
        if (request.getCompteId() == null) {
            throw new IllegalArgumentException("compteId est obligatoire");
        }
        if (request.getType() == null) {
            throw new IllegalArgumentException("Le type de transaction est obligatoire (DEPOT ou RETRAIT)");
        }
        if (request.getMontant() == null || request.getMontant() <= 0) {
            throw new IllegalArgumentException("Le montant doit être strictement positif");
        }

        Compte compte = getCompte(request.getCompteId());
        double montant = request.getMontant();

        if (request.getType() == TypeTransaction.RETRAIT) {
            if (compte.getSolde() < montant) {
                throw new IllegalArgumentException(String.format(
                        "Solde insuffisant : solde = %.2f, retrait demandé = %.2f", compte.getSolde(), montant));
            }
            compte.setSolde(compte.getSolde() - montant);
        } else {
            compte.setSolde(compte.getSolde() + montant);
        }

        Transaction transaction = new Transaction();
        transaction.setMontant(montant);
        transaction.setDate(parseDate(request.getDate()));
        transaction.setType(request.getType());
        transaction.setCompte(compte);
        // le compte est "managed" : son nouveau solde est enregistré au commit
        return transactionRepository.save(transaction);
    }

    public List<Transaction> transactionsDuCompte(Long compteId) {
        return transactionRepository.findByCompte(getCompte(compteId));
    }

    /**
     * Convertit "2024-11-18" ou "2024/11/18" en LocalDate.
     * L'énoncé utilise les deux formats ; sans date, on prend la date du jour.
     */
    static LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return LocalDate.now();
        }
        try {
            return LocalDate.parse(value.trim().replace('/', '-'));
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Date invalide : '" + value + "' (formats acceptés : yyyy-MM-dd ou yyyy/MM/dd)");
        }
    }
}
