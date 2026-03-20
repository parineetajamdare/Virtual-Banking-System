package com.vbs.demo.controller;

import com.vbs.demo.dto.DisplayDto;
import com.vbs.demo.dto.LoginDto;
import com.vbs.demo.dto.UpdateDto;
import com.vbs.demo.models.History;
import com.vbs.demo.models.Transaction;
import com.vbs.demo.models.User;
import com.vbs.demo.repositories.HistoryRepo;
import com.vbs.demo.repositories.TransactionRepo;
import com.vbs.demo.repositories.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
public class UserController {
    @Autowired
    UserRepo userRepo;

    @Autowired
    HistoryRepo historyRepo;

    @Autowired
    TransactionRepo transactionRepo;

@PostMapping("/register")
    public String register(@RequestBody User user)
    {
        userRepo.save(user);
        History h1 = new History();
        h1.setDescription("New user "+user.getUsername()+" signed up ");
        historyRepo.save(h1);
        return "Signup Successful";
    }

@PostMapping("/login")
    public String login(@RequestBody LoginDto log)
    {
         User user = userRepo.findByUsername(log.getUsername());

         if(!log.getUsername().equals(user.getUsername()))
         {
             return "User not found";
         }
        if(!log.getPassword().equals(user.getPassword()))
        {
            return "Password incorrect";
        }
        if(!log.getRole().equals(user.getRole()))
        {
            return "Incorrect role";
        }
        History h1 = new History();
        h1.setDescription("User "+user.getUsername()+" logged in ");
        historyRepo.save(h1);
        return String.valueOf(user.getId());

    }

    @GetMapping("/get-details/{id}")
    public DisplayDto displayDto(@PathVariable int id)
    {
        User user = userRepo.findById(id)
                .orElseThrow(()->new RuntimeException("User not found"));
        DisplayDto displayDto = new DisplayDto();
        displayDto.setUsername(user.getUsername());
        displayDto.setBalance(user.getBalance());
        return displayDto;
    }

    @PostMapping("/update")
    public String update(@RequestBody UpdateDto update)
    {
        User user = userRepo.findById(update.getId())
                .orElseThrow(()->new RuntimeException("Not found"));
        if(update.getKey().equalsIgnoreCase("name"))
        {
            if(update.getValue().equals(user.getName())) return "Name cannot be same";
            user.setName(update.getValue());
            History h1 = new History();
            h1.setDescription("User "+user.getUsername()+" updated name");
            historyRepo.save(h1);
        }
        else if(update.getKey().equalsIgnoreCase("email"))
        {
            if(update.getValue().equals(user.getEmail())) return "Email cannot be same";
            user.setEmail(update.getValue());
            History h1 = new History();
            h1.setDescription("User "+user.getUsername()+" updated email");
            historyRepo.save(h1);

        }
        else if(update.getKey().equalsIgnoreCase("password"))
        {
            if(update.getValue().equals(user.getPassword())) return "Password cannot be same";
            user.setPassword(update.getValue());
            History h1 = new History();
            h1.setDescription("User "+user.getUsername()+" updated password");
            historyRepo.save(h1);

        }
        else {
            return "Invalid key";
        }
        userRepo.save(user);
        return "Updated Successfully";
    }

    @PostMapping("/add/{adminId}")
    public String add(@RequestBody User user, @PathVariable int adminId)
    {
        History h1 = new History();
        h1.setDescription("Admin "+adminId+" created user "+user.getUsername());
        userRepo.save(user);
        if(user.getBalance()>0)
        {
            User user2 = userRepo.findByUsername(user.getUsername());
            Transaction t = new Transaction();
            t.setAmount(user.getBalance());
            t.setCurrBalance(user.getBalance());
            t.setDescription("Rs "+user.getBalance()+" Deposit Successful");
            t.setUserId(user.getId());
            transactionRepo.save(t);
        }
        historyRepo.save(h1);
        return "Added Successfully";
    }

    @DeleteMapping("delete-user/{userId}/admin/{adminId}")
    public String delete(@PathVariable int userId,@PathVariable int adminId)
    {
        User user = userRepo.findById(userId)
                .orElseThrow(()->new RuntimeException("Not found"));
        if(user.getBalance()>0)
        {
            return "Balance should be zero";
        }
        History h1 = new History();
        h1.setDescription("Admin "+adminId+" deleted user "+user.getUsername());
        historyRepo.save(h1);
        userRepo.delete(user);
        return "User Deleted Successfully";
    }

    @GetMapping("/users")

    public List<User> getAllUsers(@RequestParam String sortBy, @RequestParam String order)
    {
        Sort sort;
        if(order.equalsIgnoreCase("desc"))
        {
            sort = Sort.by(sortBy).descending();
        }
        else
        {
            sort = Sort.by(sortBy).ascending();
        }
        return userRepo.findAllByRole("customer",sort);
    }

    @GetMapping("/users/{keyword}")
    public List<User> getUsers(@PathVariable String keyword)
    {
        return userRepo.findByUsernameContainingIgnoreCaseAndRole(keyword,"customer");
    }
}
