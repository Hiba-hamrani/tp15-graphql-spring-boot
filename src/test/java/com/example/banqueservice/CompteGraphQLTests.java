package com.example.banqueservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.graphql.test.autoconfigure.tester.AutoConfigureGraphQlTester;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.test.annotation.DirtiesContext;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests de l'API GraphQL sans serveur HTTP (GraphQlTester appelle directement le moteur GraphQL).
 * Chaque test repart d'une base neuve contenant les 2 comptes de DataInitializer :
 * id 1 = 1500 (COURANT), id 2 = 3000 (EPARGNE).
 */
@SpringBootTest
@AutoConfigureGraphQlTester
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class CompteGraphQLTests {

    @Autowired
    private GraphQlTester graphQlTester;

    @Test
    void allComptes_retourneLesComptesInitiaux() {
        graphQlTester.document("{ allComptes { id solde dateCreation type } }")
                .execute()
                .path("allComptes").entityList(Map.class).hasSize(2)
                .path("allComptes[0].solde").entity(Double.class).isEqualTo(1500.0)
                .path("allComptes[0].dateCreation").entity(String.class).isEqualTo("2024-11-18")
                .path("allComptes[1].type").entity(String.class).isEqualTo("EPARGNE");
    }

    @Test
    void compteById_avecVariable() {
        graphQlTester.document("query($id: ID) { compteById(id: $id) { id type } }")
                .variable("id", 1)
                .execute()
                .path("compteById.id").entity(String.class).isEqualTo("1")
                .path("compteById.type").entity(String.class).isEqualTo("COURANT");
    }

    @Test
    void compteById_inexistant_renvoieUneErreurClaire() {
        graphQlTester.document("{ compteById(id: 42) { id } }")
                .execute()
                .errors()
                .satisfy(errors -> {
                    assertThat(errors).hasSize(1);
                    assertThat(errors.get(0).getMessage()).isEqualTo("Compte 42 not found");
                    assertThat(errors.get(0).getPath()).isEqualTo("compteById");
                });
    }

    @Test
    void saveCompte_accepteLaDateAvecDesSlashes() {
        graphQlTester.document("""
                        mutation {
                          saveCompte(compte: {solde: 2000.0, dateCreation: "2024/11/18", type: EPARGNE}) {
                            id solde dateCreation type
                          }
                        }""")
                .execute()
                .path("saveCompte.id").entity(String.class).isEqualTo("3")
                .path("saveCompte.solde").entity(Double.class).isEqualTo(2000.0)
                .path("saveCompte.dateCreation").entity(String.class).isEqualTo("2024-11-18")
                .path("saveCompte.type").entity(String.class).isEqualTo("EPARGNE");
    }

    @Test
    void totalSolde_calculeCountSumAverage() {
        graphQlTester.document("{ totalSolde { count sum average } }")
                .execute()
                .path("totalSolde.count").entity(Integer.class).isEqualTo(2)
                .path("totalSolde.sum").entity(Double.class).isEqualTo(4500.0)
                .path("totalSolde.average").entity(Double.class).isEqualTo(2250.0);
    }

    @Test
    void addTransaction_depot_metAJourLeSolde() {
        graphQlTester.document("""
                        mutation {
                          addTransaction(transaction: {compteId: 1, montant: 500.0, date: "2024/11/18", type: DEPOT}) {
                            id montant date type compte { id solde }
                          }
                        }""")
                .execute()
                .path("addTransaction.montant").entity(Double.class).isEqualTo(500.0)
                .path("addTransaction.date").entity(String.class).isEqualTo("2024-11-18")
                .path("addTransaction.compte.id").entity(String.class).isEqualTo("1")
                .path("addTransaction.compte.solde").entity(Double.class).isEqualTo(2000.0);
    }

    @Test
    void addTransaction_retraitSuperieurAuSolde_estRefuse() {
        graphQlTester.document("""
                        mutation {
                          addTransaction(transaction: {compteId: 1, montant: 9999.0, type: RETRAIT}) { id }
                        }""")
                .execute()
                .errors()
                .satisfy(errors -> assertThat(errors.get(0).getMessage()).startsWith("Solde insuffisant"));

        // le solde n'a pas bougé
        graphQlTester.document("{ compteById(id: 1) { solde } }")
                .execute()
                .path("compteById.solde").entity(Double.class).isEqualTo(1500.0);
    }

    @Test
    void transactionStats_et_compteTransactions() {
        graphQlTester.document("""
                        mutation {
                          addTransaction(transaction: {compteId: 1, montant: 500.0, type: DEPOT}) { id }
                        }""").execute().errors().verify();
        graphQlTester.document("""
                        mutation {
                          addTransaction(transaction: {compteId: 1, montant: 200.0, type: RETRAIT}) { id }
                        }""").execute().errors().verify();

        graphQlTester.document("{ compteTransactions(id: 1) { id montant type } }")
                .execute()
                .path("compteTransactions").entityList(Map.class).hasSize(2);

        graphQlTester.document("{ transactionStats { count sumDepots sumRetraits } }")
                .execute()
                .path("transactionStats.count").entity(Integer.class).isEqualTo(2)
                .path("transactionStats.sumDepots").entity(Double.class).isEqualTo(500.0)
                .path("transactionStats.sumRetraits").entity(Double.class).isEqualTo(200.0);

        graphQlTester.document("{ compteById(id: 1) { solde } }")
                .execute()
                .path("compteById.solde").entity(Double.class).isEqualTo(1800.0);
    }
}
