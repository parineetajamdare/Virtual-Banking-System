package com.vbs.demo.controller;

import com.vbs.demo.dto.TransactionDto;
import com.vbs.demo.dto.TransferDto;
import com.vbs.demo.models.History;
import com.vbs.demo.models.Transaction;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.HistoryRepo;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class TransactionController {
    @Autowired
    UserRepo userRepo;

    @Autowired
    TransactionRepo transactionRepo;

    @Autowired
    HistoryRepo historyRepo;

    @PostMapping("/deposit")
    public String deposit(@RequestBody TransactionDto trans)
    {
        User user = userRepo.findById(trans.getId())
                .orElseThrow(()->new RuntimeException("Not found"));
        double newBalance = user.getBalance() + trans.getAmount();
        user.setBalance(newBalance);
        userRepo.save(user);

        Transaction t = new Transaction();
        t.setAmount(trans.getAmount());
        t.setCurrBalance(newBalance);
        t.setDescription("Rs "+trans.getAmount()+" deposit successful");
        t.setUserId(trans.getId());
        transactionRepo.save(t);
        History h1 = new History();
        h1.setDescription("User "+user.getUsername()+" deposited Rs "+trans.getAmount());
        historyRepo.save(h1);
        return "Deposit Successful";
    }

    @PostMapping("/withdraw")
    public String withdraw(@RequestBody TransactionDto trans)
    {
        User user = userRepo.findById(trans.getId())
                .orElseThrow(()->new RuntimeException("Not found"));
        double newBalance = user.getBalance() - trans.getAmount();
        if(newBalance<0)
        {
            return "Balance not sufficient";
        }
        user.setBalance(newBalance);
        userRepo.save(user);

        Transaction t = new Transaction();
        t.setAmount(trans.getAmount());
        t.setCurrBalance(newBalance);
        t.setDescription("Rs "+trans.getAmount()+" withdrawal successful");
        t.setUserId(trans.getId());
        transactionRepo.save(t);

        History h1 = new History();
        h1.setDescription("User "+user.getUsername()+" withdraw Rs "+trans.getAmount());
        historyRepo.save(h1);
        return "Withdrawal  Successful";
    }

    @PostMapping("/transfer")
    public String transfer(@RequestBody TransferDto transfer)
    {
        User sender = userRepo.findById(transfer.getId())
                .orElseThrow(()->new RuntimeException("User not found"));
        User receiver = userRepo.findByUsername(transfer.getUsername());
        if(receiver == null)
        {
            return "User not found";
        }
        if(transfer.getAmount() < 1)
        {
            return "Invalid amount";
        }
        if(sender.getId() == receiver.getId())
        {
            return "Self transfer not allowed";
        }

        double sBalance = sender.getBalance() - transfer.getAmount();
        double rBalance = receiver.getBalance() + transfer.getAmount();
        if(sBalance < 0 )
        {
            return "Insufficient balance";
        }
        sender.setBalance(sBalance);
        receiver.setBalance(rBalance);

        userRepo.save(sender);
        userRepo.save(receiver);

        Transaction t1 = new Transaction();
        Transaction t2 = new Transaction();

        t1.setAmount(transfer.getAmount());
        t1.setCurrBalance(sBalance);
        t1.setDescription("Rs "+transfer.getAmount()+" sent to user "+transfer.getUsername());
        t1.setUserId(transfer.getId());

        t2.setAmount(transfer.getAmount());
        t2.setCurrBalance(rBalance);
        t2.setDescription("Rs "+transfer.getAmount()+" received from user "+sender.getUsername());
        t2.setUserId(receiver.getId());

        transactionRepo.save(t1);
        transactionRepo.save(t2);

        History h1 = new History();
        h1.setDescription("User "+sender.getUsername()+" transferred Rs "+transfer.getAmount()+" to user "+receiver.getUsername());
        historyRepo.save(h1);
        return "Transfer Successful";
    }

    @GetMapping("/passbook/{id}")
    public List<Transaction> getPassbook(@PathVariable int id)
    {
        return transactionRepo.findAllByUserId(id);
    }

}
