
// Addition 8 - Addition of this whole file with explanation in readme.pdf file

package com.comp5348.banktransaction.service;

import com.comp5348.banktransaction.model.Account;
import com.comp5348.banktransaction.model.Customer;
import com.comp5348.banktransaction.repository.AccountRepository;
import com.comp5348.banktransaction.repository.CustomerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class RevenueAccountInitialiser implements CommandLineRunner {
    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    /* Because we have annotated the RevenueAccountInitialiser class as a "@Component",
     we dont need to annotate the constructor with "@Autowired" as
    SpringBoot will already perform the dependency injections
    */
    public RevenueAccountInitialiser(AccountRepository accountRepository, CustomerRepository customerRepository) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }


    @Override
    public void run(String... args){
        if (!accountRepository.existsByAccountType(Account.AccountType.REVENUE)){
            // Checking to see if the bank self customer exists.
            Customer customer = customerRepository.findById(1L).orElse(null);


            if(customer == null){ // If the customer does not exist, that means the revenue account also cannot exist as account needs to be owned by a customer, so we create both.
                customer = new Customer("Bank", "Self");
                customerRepository.save(customer);
                // now we have the customer, we can create the account
                Account account = new Account(customer, "Bank Revenue Account", 3, null);
                accountRepository.save(account);
            } else { // Bank Self customer exists, now checking if revenue account exists.
                // If revenue account doesnt exists, create it, else do nothing.
                if (!accountRepository.existsByAccountType(Account.AccountType.REVENUE)){
                    Account account = new Account(customer, "Bank Revenue Account", 3, null);
                    accountRepository.save(account);
                }
            }
        }
    }
}
