package com.example.picpaysimplificado.services;

import com.example.picpaysimplificado.domain.transaction.Transaction;
import com.example.picpaysimplificado.domain.user.User;
import com.example.picpaysimplificado.dtos.TransactionDTO;
import com.example.picpaysimplificado.repositories.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Service
public class TransactionService {
    @Autowired
    private UserService userService;

    @Autowired
    private TransactionRepository repository;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private NotificationService notificationService;

    public Transaction createTransaction(TransactionDTO transaction) throws Exception{
        User sender = this.userService.findUserById(transaction.senderID());
        User receiver = this.userService.findUserById(transaction.receiverID());

        userService.validateTransaction(sender, transaction.value());

        boolean isAuthorized = this.authorizedTransaction(sender, transaction.value());
        if (!isAuthorized){
            throw new Exception("Transação não Autorizada!");
        }

        Transaction newtransaction = new Transaction();
        newtransaction.setAmount(transaction.value());
        newtransaction.setSender(sender);
        newtransaction.setReceiver(receiver);
        newtransaction.setTimestamp(LocalDateTime.now());

        sender.setBalance(sender.getBalance().subtract(transaction.value()));
        receiver.setBalance(receiver.getBalance().add(transaction.value()));

        this.repository.save(newtransaction);
        this.userService.saveUser(sender);
        this.userService.saveUser(receiver);
        this.notificationService.sendNotification(sender, "Transação Realizada!");
        this.notificationService.sendNotification(receiver, "Transação Recebida!");


        return newtransaction;



    }

    public boolean authorizedTransaction(User sender, BigDecimal value){
        ResponseEntity<Map> autorizedResponse =
                restTemplate.getForEntity("https://util.devi.tools/api/v2/authorize", Map.class);

        if (autorizedResponse.getStatusCode() == HttpStatus.OK) {

            Map body = autorizedResponse.getBody();
            Map data = (Map) body.get("data");

            Boolean autorizado = (Boolean) data.get("authorization");

            return autorizado != null && autorizado;
        }
        else return false;
    }


}
