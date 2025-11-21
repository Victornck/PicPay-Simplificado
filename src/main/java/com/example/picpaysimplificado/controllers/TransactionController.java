package com.example.picpaysimplificado.controllers;

import com.example.picpaysimplificado.domain.transaction.Transaction;
import com.example.picpaysimplificado.dtos.TransactionDTO;
import com.example.picpaysimplificado.services.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/transactions")
public class TransactionController {
    @Autowired
    private TransactionService transactionService;

    @PostMapping
    public ResponseEntity<Transaction> createTransaction(@RequestBody TransactionDTO transaction) throws Exception{
        Transaction newtransaction = this.transactionService.createTransaction(transaction);
        return new ResponseEntity<>(newtransaction, HttpStatus.OK);
    }
}
