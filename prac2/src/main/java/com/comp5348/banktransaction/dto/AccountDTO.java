package com.comp5348.banktransaction.dto;

import com.comp5348.banktransaction.model.Account;
import com.comp5348.banktransaction.model.TransactionRecord;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.Set;

/**
 * Data Transfer Object for Account.
 */
@Getter
@Setter
@JsonInclude(Include.NON_EMPTY)
public class AccountDTO {
    private Long id;
    private CustomerDTO customer;
    private String name;
    // Modification 5
    private BigDecimal balance;
    // Addition 4 - Addition of account type attribute to the AccountDTO to reflect addition of account type attribute in Account entity
    private Account.AccountType accountType;
    // Addition 18.1
    private Float merchantFee;

    /**
     * The set of transaction records associated with the account.
     */
    private Set<TransactionRecordDTO> transactionRecords = new HashSet<>();


    /**
     * Constructs an AccountDTO from an Account entity.
     *
     * @param accountEntity the account entity
     */
    public AccountDTO(Account accountEntity) {
        this(accountEntity, false);
    }

    /**
     * Constructs an AccountDTO from an Account entity.
     *
     * @param accountEntity          the account entity
     * @param includeRelatedEntities whether to include related entities
     */
    public AccountDTO(Account accountEntity, boolean includeRelatedEntities) {
        this.id = accountEntity.getId();
        this.balance = accountEntity.getBalance().setScale(2, RoundingMode.HALF_UP);
        this.name = accountEntity.getName();
        // Addition 4.2 - Addition of logic to assign accountType attribute the correct value
        this.accountType = accountEntity.getAccountType();
        // Addition 18.2
        this.merchantFee = accountEntity.getMerchantFee();

        if (includeRelatedEntities) {
            this.customer = new CustomerDTO(accountEntity.getCustomer());
            for (TransactionRecord fromTransactionRecord : accountEntity.getFromTransactionRecords()) {
                transactionRecords.add(new TransactionRecordDTO(fromTransactionRecord));
            }
            for (TransactionRecord toTransactionRecord : accountEntity.getToTransactionRecords()) {
                transactionRecords.add(new TransactionRecordDTO(toTransactionRecord));
            }
        }
    }
}