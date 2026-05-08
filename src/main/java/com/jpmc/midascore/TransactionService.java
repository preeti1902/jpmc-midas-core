package com.jpmc.midascore;

import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.repository.TransactionRepository;
import com.jpmc.midascore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TransactionService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private IncentiveApiClient incentiveApiClient;

    public void processTransaction(Transaction transaction) {

        //Check sender exists
        UserRecord sender = userRepository.findById(transaction.getSenderId());
        if(sender == null) {
            System.out.println("Invalid: sender " + transaction.getSenderId() + " not found");
            return;
        }

        //Check recipient exists
        UserRecord recipient = userRepository.findById(transaction.getRecipientId());
        if (recipient == null) {
            System.out.println("Invalid: recipient " + transaction.getRecipientId() + " not found");
            return;
        }

        //Check sender has enough balance
        if (sender.getBalance() < transaction.getAmount()) {
            System.out.println("Invalid: insufficient balance");
            return;
        }

        float incentiveAmount = incentiveApiClient.getIncentive(transaction);
        System.out.println(incentiveAmount);

        //Update balances
        sender.setBalance(sender.getBalance() - transaction.getAmount());
        recipient.setBalance(recipient.getBalance() + transaction.getAmount() + incentiveAmount);
        System.out.println("After incentive: " + recipient.getBalance());

        //Save the updated users back to the database
        userRepository.save(sender);
        userRepository.save(recipient);

        //Save a record of this transaction
        TransactionRecord record = new TransactionRecord(sender, recipient, transaction.getAmount(), incentiveAmount);
        transactionRepository.save(record);

        System.out.println("Processed: " + sender.getName() + " -> " + recipient.getName() + " amount: " + transaction.getAmount());

        // Print wilbur's balance
        userRepository.findAll().forEach(user -> {
            if (user.getName() != null && user.getName().toLowerCase().contains("wilbur")) {
                System.out.println(">>> wilbur's balance: " + user.getBalance());
            }
        });
    }
}
