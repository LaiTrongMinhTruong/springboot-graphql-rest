package vn.iotstar.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import vn.iotstar.entity.Account;
import vn.iotstar.model.AccountModel;
import vn.iotstar.repository.AccountRepository;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    public List<Account> findAll() {
        return accountRepository.findAll();
    }

    public Optional<Account> findById(Long id) {
        return accountRepository.findById(id);
    }

    public List<Account> findByFullName(String fullName) {
        return accountRepository.findByFullNameContainingIgnoreCase(fullName);
    }

    public List<Account> findByEmail(String email) {
        return accountRepository.findByEmailContainingIgnoreCase(email);
    }

    public Account createAccount(AccountModel model) {
        Account account = new Account();
        account.setEmail(model.getEmail());
        account.setFullName(model.getFullName());
        account.setImages(model.getImages());
        account.setAddress(model.getAddress());
        account.setPassword(model.getPassword());
        return accountRepository.save(account);
    }

    public Account updateAccount(AccountModel model) {
        if (model.getId() == null) {
            throw new IllegalArgumentException("Account id is required for update");
        }
        Account existing = accountRepository.findById(model.getId())
                .orElseThrow(() -> new IllegalArgumentException("Account not found with id: " + model.getId()));
        existing.setEmail(model.getEmail());
        existing.setFullName(model.getFullName());
        if (model.getImages() != null) {
            existing.setImages(model.getImages());
        }
        if (model.getAddress() != null) {
            existing.setAddress(model.getAddress());
        }
        if (model.getPassword() != null) {
            existing.setPassword(model.getPassword());
        }
        return accountRepository.save(existing);
    }

    public Account deleteAccountById(Long id) {
        Account existing = accountRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Account not found with id: " + id));
        accountRepository.delete(existing);
        return existing;
    }
}
