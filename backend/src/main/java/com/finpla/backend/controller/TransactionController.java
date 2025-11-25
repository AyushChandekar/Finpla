package com.finpla.backend.controller;

import com.finpla.backend.dto.CreateTransactionReq;
import com.finpla.backend.dto.TransactionDto;
import com.finpla.backend.model.Transaction;
import com.finpla.backend.model.User;
import com.finpla.backend.repository.TransactionRepository;
import com.finpla.backend.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/transactions")
public class TransactionController {
    private final TransactionRepository txRepo;
    private final UserRepository userRepo;

    public TransactionController(TransactionRepository txRepo, UserRepository userRepo) {
        this.txRepo = txRepo;
        this.userRepo = userRepo;
    }

    @GetMapping
    public List<TransactionDto> list(@RequestHeader("X-User-Email") String email) {
        User user = getOrCreateUser(email);
        return txRepo.findByUserOrderByDateDesc(user).stream().map(this::toDto).collect(Collectors.toList());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionDto create(@RequestHeader("X-User-Email") String email,
                                 @Valid @RequestBody CreateTransactionReq req) {
        User user = getOrCreateUser(email);
        Transaction t = new Transaction();
        t.user = user;
        t.amount = req.amount;
        t.type = req.type;
        t.category = req.category;
        t.date = req.date;
        t.notes = req.notes;
        return toDto(txRepo.save(t));
    }
    
    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void deleteAll(@RequestHeader("X-User-Email") String email) {
        User user = getOrCreateUser(email);
        txRepo.deleteByUser(user);
    }

    private User getOrCreateUser(String email) {
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Missing X-User-Email header");
        Optional<User> existing = userRepo.findByEmail(email);
        if (existing.isPresent()) return existing.get();
        User u = new User();
        u.email = email;
        u.firebaseUid = email; // placeholder mapping
        u.displayName = email;
        return userRepo.save(u);
    }

    private TransactionDto toDto(Transaction t) {
        TransactionDto d = new TransactionDto();
        d.id = t.id;
        d.amount = t.amount;
        d.type = t.type;
        d.category = t.category;
        d.date = t.date;
        d.notes = t.notes;
        return d;
    }
}
