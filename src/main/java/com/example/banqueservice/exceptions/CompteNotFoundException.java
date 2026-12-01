package com.example.banqueservice.exceptions;

/** Levée quand aucun compte ne correspond à l'identifiant demandé. */
public class CompteNotFoundException extends RuntimeException {
    public CompteNotFoundException(Long id) {
        super(String.format("Compte %s not found", id));
    }
}
