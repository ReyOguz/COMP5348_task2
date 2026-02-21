package com.comp5348.banktransaction.dto;

import com.comp5348.banktransaction.model.Account;
import com.comp5348.banktransaction.model.TransactionRecord;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * Data Transfer Object for TransactionRecord.
 */
@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TransactionRecordDTO {
    private long id;
    private BigDecimal amount;
    private String memo;
    private LocalDateTime time;
    private AccountDTO toAccount;
    private AccountDTO fromAccount;
    private TransactionRecord.TransactionType transactionType;

    public TransactionRecordDTO(TransactionRecord entity) {
        this.id = entity.getId();
        this.memo = entity.getMemo();
        // Modification 4
        this.amount = entity.getAmount().setScale(2, RoundingMode.HALF_UP);
        this.time = entity.getTime();
        // Addition 19
        this.transactionType = entity.getTransactionType();

        Account toAccount = entity.getToAccount();
        if (toAccount != null) {
            this.toAccount = new AccountDTO(toAccount);
        }
        Account fromAccount = entity.getFromAccount();
        if (fromAccount != null) {
            this.fromAccount = new AccountDTO(fromAccount);
        }
    }
}
