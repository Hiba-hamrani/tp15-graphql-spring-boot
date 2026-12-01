package com.example.banqueservice.repositories;

import com.example.banqueservice.entities.Compte;
import com.example.banqueservice.entities.Transaction;
import com.example.banqueservice.enums.TypeTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByCompte(Compte compte);

    /** Somme des montants d'un type donné (0 s'il n'y a aucune transaction de ce type). */
    @Query("select coalesce(sum(t.montant), 0.0) from Transaction t where t.type = :type")
    double sumByType(@Param("type") TypeTransaction type);
}
