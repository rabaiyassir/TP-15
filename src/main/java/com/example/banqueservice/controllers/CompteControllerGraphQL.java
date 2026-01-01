package com.example.banqueservice.controllers;

import com.example.banqueservice.dto.Stats;
import com.example.banqueservice.dto.TransactionStats;
import com.example.banqueservice.entities.Compte;
import com.example.banqueservice.repositories.CompteRepository;
import com.example.banqueservice.repositories.TransactionRepository;
import com.example.banqueservice.entities.Transaction;
import com.example.banqueservice.dto.TransactionRequest;
import lombok.AllArgsConstructor;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.List;

@Controller
@AllArgsConstructor
public class CompteControllerGraphQL {
    private CompteRepository accountRepository;
    private TransactionRepository txnRepository;

    @QueryMapping
    public List<Compte> allComptes() {
        return accountRepository.findAll();
    }

    @QueryMapping
    public Compte compteById(@Argument Long id) {
        Compte compte = accountRepository.findById(id).orElse(null);
        if (compte == null)
            throw new RuntimeException(String.format("Compte %s not found", id));
        else
            return compte;
    }

    @MutationMapping
    public Compte createAccount(@Argument Compte compte) {
        return accountRepository.save(compte);
    }

    @QueryMapping
    public Stats totalSolde() {
        long count = accountRepository.count();
        double sum = accountRepository.sumSoldes();
        double average = count > 0 ? sum / count : 0;
        return new Stats(count, sum, average);
    }

    @MutationMapping
    public Transaction addTransaction(@Argument TransactionRequest transactionRequest) {
        Compte compte = accountRepository.findById(transactionRequest.compteId())
                .orElseThrow(() -> new RuntimeException("Compte " + transactionRequest.compteId() + " not found"));

        Transaction transaction = new Transaction();
        transaction.setMontant(transactionRequest.montant());
        transaction.setDate(transactionRequest.date());
        transaction.setType(transactionRequest.type());
        transaction.setCompte(compte);

        return txnRepository.save(transaction);
    }

    @QueryMapping
    public List<Transaction> compteTransactions(@Argument Long id) {
        Compte compte = accountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compte " + id + " not found"));
        return txnRepository.findByCompte(compte);
    }

    @QueryMapping
    public List<Transaction> allTransactions() {
        return txnRepository.findAll();
    }

    @QueryMapping
    public TransactionStats transactionStats() {
        long count = txnRepository.count();
        double sumDepots = txnRepository.sumByType(com.example.banqueservice.enums.TypeTransaction.DEPOT);
        double sumRetraits = txnRepository.sumByType(com.example.banqueservice.enums.TypeTransaction.RETRAIT);

        return new TransactionStats(count, sumDepots, sumRetraits);
    }
}
