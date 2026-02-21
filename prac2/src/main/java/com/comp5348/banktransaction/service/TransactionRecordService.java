package com.comp5348.banktransaction.service;

import com.comp5348.banktransaction.dto.TransactionRecordDTO;
import com.comp5348.banktransaction.errors.InsufficientBalanceException;
import com.comp5348.banktransaction.errors.NegativeTransferAmountException;
import com.comp5348.banktransaction.model.Account;
import com.comp5348.banktransaction.model.TransactionRecord;
import com.comp5348.banktransaction.repository.AccountRepository;
import com.comp5348.banktransaction.repository.CustomerRepository;
import com.comp5348.banktransaction.repository.TransactionRecordRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.function.BiFunction;

// ADDITION 20 - consists of all changes to handle deduction of merchant fee functionality.
/**
 * Business logic for creating and managing transactions (transfer / deposit).
 */
@Service
public class TransactionRecordService {
    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final TransactionRecordRepository transactionRecordRepository;

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired
    public TransactionRecordService(AccountRepository accountRepository, CustomerRepository customerRepository, TransactionRecordRepository transactionRecordRepository) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
        this.transactionRecordRepository = transactionRecordRepository;
    }

    @Transactional
    public TransactionRecordDTO performTransaction(
            Long fromCustomerId, Long fromAccountId,
            Long toCustomerId, Long toAccountId,
            Double amount, String memo)
            throws InsufficientBalanceException, HttpClientErrorException {

        if (amount <= 0) {
            throw new NegativeTransferAmountException();
        }

        /*
        If statement below operates on fromAccount.
        Logic remains unchanged as whole amount is deducted
        from this account and fee deduction only reflected on deposited
        amount in the toAccount.
        */
        Account fromAccount = null;
        if (fromAccountId != null) {
            fromAccount = accountRepository
                    .findByIdAndCustomer(fromAccountId, customerRepository.getReferenceById(fromCustomerId))
                    .orElseThrow();
            entityManager.refresh(fromAccount);

            // Changed previous logic with object methods to accommodate for Account.balance type change.
            // Logic = checking to make sure fromAccount balance is enough to transfer amount.
            if (fromAccount.getBalance().compareTo(BigDecimal.valueOf(amount)) < 0 ) {
                throw new InsufficientBalanceException();
            }

            // Changed input to BigDecimal type instead of Double.
            fromAccount.modifyBalance(new BigDecimal(-amount));
            accountRepository.save(fromAccount);
        }

        Account toAccount = null;
        if (toAccountId != null) {
            toAccount = accountRepository
                    .findByIdAndCustomer(toAccountId, customerRepository.getReferenceById(toCustomerId))
                    .orElseThrow();

            // If statement below implements merchant fee deduction for transfers and deposits to business accounts
            // First checking if toAccount is of business type
            if (toAccount.getAccountType() == Account.AccountType.BUSINESS){

                // Getting the revenue account.
                Account revenueAccount = accountRepository.findByAccountType(Account.AccountType.REVENUE);

                // Calculating fee, deducting amount to be deposited to toAccount and rounding fee to 2 decimal places
                double fee = amount * toAccount.getMerchantFee();
                amount = amount - fee;
                BigDecimal bigDecimalFee = new BigDecimal(fee).setScale(2, RoundingMode.HALF_UP);

                // Adding fee to revenue account's balance
                revenueAccount.modifyBalance(bigDecimalFee);
                accountRepository.save(revenueAccount);

                /*
                Creating addition transaction record for fee.
                Since amount gets deducted from the business account,
                the fromAccount argument takes the value of the toAccount
                which is the business account
                */
                TransactionRecord revenueTransactionRecord = new TransactionRecord(bigDecimalFee, revenueAccount, toAccount, memo, TransactionRecord.TransactionType.FEE);
                transactionRecordRepository.save(revenueTransactionRecord);
            }
            // Rounding and adding final account to balance of toAccount after amount has been potentially processed.
            // "Potentially" meaning fee deducted only if toAccount is Business type.
            BigDecimal finalAmount = new BigDecimal(amount).setScale(2, RoundingMode.HALF_UP);
            toAccount.modifyBalance(finalAmount);
            accountRepository.save(toAccount);
        }

        // Adding amount transfer record to transaction records table.
        TransactionRecord transactionRecord = new TransactionRecord(new BigDecimal(amount), toAccount, fromAccount, memo, TransactionRecord.TransactionType.TRANSFERorDEPOSIT);
        transactionRecordRepository.save(transactionRecord);

        return new TransactionRecordDTO(transactionRecord);
    }
}
