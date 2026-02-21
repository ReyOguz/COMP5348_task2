package com.comp5348.banktransaction.service;

import com.comp5348.banktransaction.dto.AccountDTO;
import com.comp5348.banktransaction.model.Account;
import com.comp5348.banktransaction.model.Customer;
import com.comp5348.banktransaction.repository.AccountRepository;
import com.comp5348.banktransaction.repository.CustomerRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Business logic for account management.
 */
@Service
public class AccountService {
    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    @Autowired
    public AccountService(AccountRepository accountRepository, CustomerRepository customerRepository) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    // Addition 16.1 - adding the merchantFee as an input param to the createAccount function
    @Transactional
    public AccountDTO createAccount(Long customerId, String name, boolean isBusiness, Float merchantFee) {
        Customer customer = customerRepository.getReferenceById(customerId);
        // Addition 7.1 - checking to see what type of account needs to be created
        int accountType;
        if (isBusiness){
            accountType = 1;
        } else {
            accountType = 0;
        }
        // Addition 7.2 - adding account type input param to pass on the info about type of account that the Account constructor need to create
        // Addition 16.2 - adding the merchantFee as an input param to Account constructor
        Account account = new Account(customer, name, accountType, merchantFee);
        account = accountRepository.save(account);
        return new AccountDTO(account, true);
    }

    @Transactional
    public AccountDTO getAccount(Long customerId, Long accountId) {
        Account account = accountRepository.findByIdAndCustomer(accountId, customerRepository.getReferenceById(customerId)).orElseThrow();
        return new AccountDTO(account, true);
    }
}
