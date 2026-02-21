package com.comp5348.banktransaction.controller;

import com.comp5348.banktransaction.dto.AccountDTO;
import com.comp5348.banktransaction.service.AccountService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Interface
 */
@RestController
@RequestMapping("/api/customer/{customerId}/account")
public class AccountController {

    private final AccountService accountService;

    @Autowired
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    /* Since we have introduced functionality to distinguish between personal and business accounts,
    we have to change "ResponseEntity<AccountDTO>" to "ResponseEntity<?>" as if in the case that
    the user wants to create a business account and doesnt give supply a merchant fee, we have to return
    an error. */
    @PostMapping
    public ResponseEntity<?> createAccount( @PathVariable Long customerId, @RequestBody CreateAccountRequest request) {

        // Addition 15 - Logic to check that if the request is to create a business account, the client also provides merchant fee, otherwise sends a 400 http response.
        if(request.isBusiness && request.merchantFee == null){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Merchant fee cannot be empty/null if account to be created is a business account");
        }

        // Addition 6 - Addition of the request.isBusiness path param as a new argument to create relevant account
        // Addition 14 - Addition of merchantFee argument to the createAccount method
        AccountDTO account = accountService.createAccount(customerId, request.accountName, request.isBusiness, request.merchantFee);
        return ResponseEntity.ok(account);

    }

    @GetMapping("/{accountId}")
    public ResponseEntity<AccountDTO> getAccount(
            @PathVariable Long customerId,
            @PathVariable Long accountId) {
        AccountDTO account = accountService.getAccount(customerId, accountId);
        return ResponseEntity.ok(account);
    }

    public static class CreateAccountRequest {
        public String accountName;
        // Addition 5 of isBusiness field for the CreateAccountRequest to allow client to pick what type of account they want to make.
        public boolean isBusiness;
        // Addition 13 - Addition of merchantFee field for request body.
        public Float merchantFee;
    }
}
