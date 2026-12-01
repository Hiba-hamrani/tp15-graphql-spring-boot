package com.example.banqueservice;

import com.example.banqueservice.entities.Compte;
import com.example.banqueservice.enums.TypeCompte;
import com.example.banqueservice.repositories.CompteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

/**
 * Insère deux comptes au démarrage (la base H2 en mémoire est vide à chaque lancement),
 * pour pouvoir tester allComptes / compteById(id: 1) tout de suite dans GraphiQL.
 */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initComptes(CompteRepository compteRepository) {
        return args -> {
            if (compteRepository.count() == 0) {
                compteRepository.save(new Compte(null, 1500.0, LocalDate.of(2024, 11, 18), TypeCompte.COURANT));
                compteRepository.save(new Compte(null, 3000.0, LocalDate.of(2024, 11, 17), TypeCompte.EPARGNE));
            }
        };
    }
}
