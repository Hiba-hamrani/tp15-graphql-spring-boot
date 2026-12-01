package com.example.banqueservice.web;

import com.example.banqueservice.dto.CompteRequest;
import com.example.banqueservice.dto.TransactionRequest;
import com.example.banqueservice.entities.Compte;
import com.example.banqueservice.entities.Transaction;
import com.example.banqueservice.enums.TypeTransaction;
import com.example.banqueservice.repositories.CompteRepository;
import com.example.banqueservice.repositories.TransactionRepository;
import com.example.banqueservice.service.BanqueService;
import lombok.AllArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;
import java.util.Map;

/**
 * Contrôleur GraphQL : chaque méthode correspond à une Query ou une Mutation du schéma
 * (src/main/resources/graphql/schema.graphqls).
 */
@Controller
@AllArgsConstructor
public class CompteControllerGraphQL {

    private final CompteRepository compteRepository;
    private final TransactionRepository transactionRepository;
    private final BanqueService banqueService;

    // ----------------------------- Comptes -----------------------------

    @QueryMapping
    public List<Compte> allComptes() {
        return compteRepository.findAll();
    }

    @QueryMapping
    public Compte compteById(@Argument Long id) {
        return banqueService.getCompte(id);
    }

    /**
     * Correction : l'énoncé reçoit directement l'entité Compte ; on reçoit le DTO CompteRequest
     * (comme dans le schéma) pour accepter la date en texte et ne jamais laisser le client fixer l'id.
     */
    @MutationMapping
    public Compte saveCompte(@Argument("compte") CompteRequest compteRequest) {
        return banqueService.saveCompte(compteRequest);
    }

    @QueryMapping
    public Map<String, Object> totalSolde() {
        long count = compteRepository.count();
        double sum = compteRepository.sumSoldes();
        double average = count > 0 ? sum / count : 0;
        return Map.of(
                "count", count,
                "sum", sum,
                "average", average
        );
    }

    // --------------------------- Transactions ---------------------------

    /**
     * Correction : dans l'énoncé le paramètre s'appelle transactionRequest alors que l'argument
     * du schéma s'appelle "transaction" → Spring ne le trouvait pas. On donne le nom explicitement.
     */
    @MutationMapping
    public Transaction addTransaction(@Argument("transaction") TransactionRequest transactionRequest) {
        return banqueService.addTransaction(transactionRequest);
    }

    @QueryMapping
    public List<Transaction> compteTransactions(@Argument Long id) {
        return banqueService.transactionsDuCompte(id);
    }

    @QueryMapping
    public List<Transaction> allTransactions() {
        return transactionRepository.findAll();
    }

    @QueryMapping
    public Map<String, Object> transactionStats() {
        long count = transactionRepository.count();
        double sumDepots = transactionRepository.sumByType(TypeTransaction.DEPOT);
        double sumRetraits = transactionRepository.sumByType(TypeTransaction.RETRAIT);
        return Map.of(
                "count", count,
                "sumDepots", sumDepots,
                "sumRetraits", sumRetraits
        );
    }
}
