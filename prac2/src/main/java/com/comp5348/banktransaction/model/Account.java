package com.comp5348.banktransaction.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.Formula;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;



/**
 * Entity object for account database table.
 */
@Getter
@NoArgsConstructor
@Entity
@Table(name="accounts") // Modification 1 - made table name "accounts" instead of account.
public class Account {

    // Addition 1
    public enum AccountType {
        PERSONAL,
        BUSINESS,
        REVENUE
    }

    @Id
    @GeneratedValue
    private long id;

    @ManyToOne
    @JoinColumn(nullable = false)
    private Customer customer;

    @Version
    private int version;

    @Column(nullable = false)
    private String name;

    // Modification 2
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    // Addition 2 - Addition of new attribute in the Account model class that reflects the addition of an account type attribute
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountType accountType;

    // Addition 11 - Addition of new attribute merchant fee.
    @Column
    private Float merchantFee;

    @OneToMany(mappedBy = "fromAccount")
    private Collection<TransactionRecord> fromTransactionRecords;

    @OneToMany(mappedBy = "toAccount")
    private Collection<TransactionRecord> toTransactionRecords;

    public Account(Customer customer, String name, int accountType, Float merchantFee) {
        this.customer = customer;
        this.name = name;
        this.fromTransactionRecords = new ArrayList<>();
        this.toTransactionRecords = new ArrayList<>();

        // Addition 3 - addition of logic in constructor to check what type of account needs to be created and assign accountType attribute with the correct value.
        if (accountType == 0){
            this.accountType = AccountType.PERSONAL;
        } else if (accountType == 1) {
            this.accountType = AccountType.BUSINESS;
        } else {
            this.accountType = AccountType.REVENUE;
        }

        // Addition 12 - addition of logic to process or assign merchant fee value.
        if ( accountType == 1 ){
            // process fee percentage given by client. makes it easier to just multiply.
            this.merchantFee = merchantFee / 100;
        } else {
            this.merchantFee = null;
        }
    }

    // Modification 3
    public void modifyBalance(BigDecimal amount) {
        this.balance = this.balance.add(amount);
    }
}