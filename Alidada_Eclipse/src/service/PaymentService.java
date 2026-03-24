package service;

import java.time.LocalDateTime;

import model.Transaction;
import model.Transaction.TransactionType;
import model.Transaction.TransactionStatus;
import model.User;
import queue.TransactionQueue;
import storage.UserRegistryADT;

public class PaymentService {

    // registry storing all the users (via ADT interface)
    private UserRegistryADT userRegistry;

    // queue that keeps all transaction records (FIFO)
    private TransactionQueue transactionQueue;

    // constructor: connect this service with registry + queue
    public PaymentService(UserRegistryADT registry, TransactionQueue queue) {
        this.userRegistry = registry;
        this.transactionQueue = queue;
    }


    // deposit money into user account
    public boolean deposit(String userId, double amount) {

        // amount must be positive
        if (amount <= 0) return false;

        // find user from registry
        User u = userRegistry.getUser(userId);
        if (u == null) return false; // user doesn't exist

        // directly add to balance
        u.addBalance(amount);

        // create a transaction record for this deposit
        Transaction t = new Transaction(
                null,                     // no sender for deposit
                userId,                   // receiver is user
                amount,
                TransactionType.DEPOSIT,  // type = deposit
                TransactionStatus.COMPLETED,
                LocalDateTime.now()
        );

        // add this transaction to queue
        transactionQueue.enqueue(t);
        return true;
    }


    // withdraw money from user's balance
    public boolean withdraw(String userId, double amount) {

        if (amount <= 0) return false;

        User u = userRegistry.getUser(userId);
        if (u == null) return false;

        // check balance and subtract
        if (!u.deductBalance(amount)) return false;

        // save withdraw record
        Transaction t = new Transaction(
                userId,
                null,
                amount,
                TransactionType.WITHDRAWAL,
                TransactionStatus.COMPLETED,
                LocalDateTime.now()
        );

        transactionQueue.enqueue(t);
        return true;
    }


    // basic transfer from sender to receiver
    public boolean pay(String senderId, String receiverId, double amount) {

        if (amount <= 0) return false;

        // grab both users
        User sender = userRegistry.getUser(senderId);
        User receiver = userRegistry.getUser(receiverId);

        // both must exist
        if (sender == null || receiver == null) return false;

        // check if sender has enough balance
        if (!sender.deductBalance(amount)) return false;

        // add money to receiver
        receiver.addBalance(amount);

        // record the transaction
        Transaction t = new Transaction(
                senderId,
                receiverId,
                amount,
                TransactionType.PAYMENT,
                TransactionStatus.COMPLETED,
                LocalDateTime.now()
        );

        transactionQueue.enqueue(t);
        return true;
    }


    // create a refund transaction (basically system → user) (due to time constraints this doesn't have front end UI)
    public boolean refund(String receiverId, double amount) {

        if (amount <= 0) return false;

        User receiver = userRegistry.getUser(receiverId);
        if (receiver == null) return false;

        // add refunded money
        receiver.addBalance(amount);

        // log the refund transaction
        Transaction t = new Transaction(
                null,                     // no sender
                receiverId,
                amount,
                TransactionType.REFUND,
                TransactionStatus.COMPLETED,
                LocalDateTime.now()
        );

        transactionQueue.enqueue(t);
        return true;
    }


    // create a fraud report (user reports something suspicious) (due to time constraints this doesn't have front end UI)
    public boolean reportFraud(String reporterId, String message) {

        // reporter must exist
        if (!userRegistry.userExists(reporterId)) return false;

        // create a fraud-type transaction
        Transaction t = new Transaction(
                reporterId,
                null,
                0,                               // fraud report has no amount
                TransactionType.FRAUD,
                TransactionStatus.REVIEW_REQUIRED,
                LocalDateTime.now()
        );

        // save the reporter’s explanation
        t.setMessage(message);

        // push to queue
        transactionQueue.enqueue(t);

        System.out.println("[Fraud Report Submitted] From user " + reporterId);
        return true;
    }


    // actual transfer used by Send Request Page (with more strict validation)
    public Transaction sendMoney(String senderId, String receiverId, double amount, String password) {

        // lookup sender + receiver
        User sender = userRegistry.getUser(senderId);
        User receiver = userRegistry.getUser(receiverId);

        // check for missing users
        if (sender == null) throw new IllegalArgumentException("Sender does not exist.");
        if (receiver == null) throw new IllegalArgumentException("Receiver does not exist.");

        // password authentication
        if (!sender.checkPassword(password)) {
            throw new IllegalArgumentException("Incorrect password.");
        }

        // must be positive amount
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive.");
        }

        // must have enough balance
        if (sender.getBalance() < amount) {
            throw new IllegalArgumentException("Insufficient balance.");
        }

        // actually move money
        sender.deductBalance(amount);
        receiver.addBalance(amount);

        // make a transaction record
        Transaction t = new Transaction(
                senderId,
                receiverId,
                amount,
                TransactionType.PAYMENT,
                TransactionStatus.COMPLETED,
                LocalDateTime.now()
        );

        // push it to queue
        transactionQueue.enqueue(t);

        return t;
    }
}
