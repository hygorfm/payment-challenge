package com.payment_challenge.service;

import com.payment_challenge.domain.transaction.Transaction;
import com.payment_challenge.domain.user.User;
import com.payment_challenge.dto.TransactionDTO;
import com.payment_challenge.repository.TransactionRepository;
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

    private UserService userService;
    private TransactionRepository repository;
    private RestTemplate restTemplate;
    private NotificationService notificationService;

    @Autowired
    public TransactionService(UserService userService,
                              TransactionRepository repository,
                              RestTemplate restTemplate,
                              NotificationService notificationService) {
        this.userService = userService;
        this.repository = repository;
        this.restTemplate = restTemplate;
        this.notificationService = notificationService;
    }

    public Transaction createTransaction(TransactionDTO transactionDTO) throws Exception {
        User sender = this.userService.findUserById(transactionDTO.senderId());
        User receiver = this.userService.findUserById(transactionDTO.receiverId());

        userService.validateTransaction(sender, transactionDTO.amount());

        boolean isAuthorized = this.authorizeTransaction(sender, transactionDTO.amount());
        if(!isAuthorized) {
            throw new Exception("Transação não autorizada");
        }

        Transaction newTransaction = Transaction.builder()
                .sender(sender)
                .receiver(receiver)
                .amount(transactionDTO.amount())
                .timestamp(LocalDateTime.now())
                .build();

        sender.setBalance(sender.getBalance().subtract(transactionDTO.amount()));
        receiver.setBalance(receiver.getBalance().add(transactionDTO.amount()));

        this.repository.save(newTransaction);
        this.userService.saveUser(sender);
        this.userService.saveUser(receiver);

        this.notificationService.sendNotification(sender, "Transação realizada com sucesso!");
        this.notificationService.sendNotification(receiver, "Transação recebida!");

        return newTransaction;
    }

    public boolean authorizeTransaction(User sender, BigDecimal amount) {
        ResponseEntity<Map> authorizationResponse = restTemplate.getForEntity("https://util.devi.tools/api/v2/authorize", Map.class);

        if(authorizationResponse.getStatusCode() == HttpStatus.OK) {
            String status = (String) authorizationResponse.getBody().get("status");
            return "success".equalsIgnoreCase(status);
        } else {
            return false;
        }
    }

}
