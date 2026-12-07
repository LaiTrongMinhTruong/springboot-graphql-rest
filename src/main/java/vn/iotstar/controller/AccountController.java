package vn.iotstar.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import vn.iotstar.entity.Account;
import vn.iotstar.model.AccountModel;
import vn.iotstar.service.AccountService;

@Controller
public class AccountController {

    @Autowired
    private AccountService accountService;

    @QueryMapping
    public List<Account> accounts() {
        return accountService.findAll();
    }

    @QueryMapping
    public Optional<Account> accountById(@Argument Long id) {
        return accountService.findById(id);
    }

    @QueryMapping
    public List<Account> accountsByFullName(@Argument String fullName) {
        return accountService.findByFullName(fullName);
    }

    @QueryMapping
    public List<Account> accountsByEmail(@Argument String email) {
        return accountService.findByEmail(email);
    }

    @MutationMapping
    public Account createAccount(@Argument AccountModel account) {
        return accountService.createAccount(account);
    }

    @MutationMapping
    public Account updateAccount(@Argument AccountModel account) {
        return accountService.updateAccount(account);
    }

    @MutationMapping
    public Account deleteAccountById(@Argument Long id) {
        return accountService.deleteAccountById(id);
    }
}
