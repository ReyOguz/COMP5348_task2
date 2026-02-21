package com.comp5348.banktransaction.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity object for transaction_record database table.
 */
@Getter
@NoArgsConstructor
@Entity
@Table(name="transaction_records")
public class TransactionRecord {

    // Addition 17.1
    public enum TransactionType {
        TRANSFERorDEPOSIT,
        FEE
    }

    @Id
    @GeneratedValue
    private long id;

    // Modification from Double to BigDecimal
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    private String memo;

    @Column(nullable = false)
    private LocalDateTime time;

    @ManyToOne
    @JoinColumn
    private Account toAccount;

    @ManyToOne
    @JoinColumn
    private Account fromAccount;

    @Version
    private int version;

    // Addition 17.2
    @Column
    @Enumerated(EnumType.STRING)
    private TransactionType transactionType;

    public TransactionRecord(BigDecimal amount, Account toAccount, Account fromAccount, String memo, TransactionType transactionType) {

        this.amount = amount;
        this.time = LocalDateTime.now();
        this.toAccount = toAccount;
        this.fromAccount = fromAccount;
        this.memo = memo;

        // Addition 17.3
        this.transactionType = transactionType;
    }
}
