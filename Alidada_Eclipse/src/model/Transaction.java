package model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Transaction {

    // Unique ID for each transaction (auto-generated)
    private final String transactionId; // used to identify each record

    // ID of the person sending money
    private String senderId; // who sends the money

    // ID of the person receiving money
    private String receiverId; // who gets the money

    // Amount of this transaction
    private double amount; // must be positive

    // Type of transaction (enum)
    private TransactionType type;

    // Current state: pending, completed, failed, etc.
    private TransactionStatus status;

    // When this transaction was created
    private final LocalDateTime timestamp; // recorded at creation time

    // Optional user message
    private String message;

    // Constructor for creating a transaction object
    public Transaction(String senderId, String receiverId, double amount,
                       TransactionType type, TransactionStatus status,
                       LocalDateTime timestamp) {

        this.transactionId = UUID.randomUUID().toString(); // generate random ID
        this.senderId = senderId;
        this.receiverId = receiverId;

        // Make sure the amount is valid
        if (amount < 0) {
            throw new IllegalArgumentException("Amount must be positive.");
        }
        this.amount = amount;

        this.type = type;
        this.status = status;
        this.timestamp = timestamp; // save the time passed in
    }

    // Getter for ID
    public String getTransactionId() {
        return transactionId;
    }

    public String getSenderId() {
        return senderId;
    }

    // Allow changing sender but since we don't have enough time to implement ADMIN role, this not used now.
    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }

    public double getAmount() {
        return amount;
    }

    // Update the transaction amount (still need positive value)
    public void setAmount(double amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("Amount cannot be negative.");
        }
        this.amount = amount;
    }

    public TransactionType getType() {
        return type;
    }

    public void setType(TransactionType type) {
        this.type = type;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public void setStatus(TransactionStatus status) {
        this.status = status;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    // Optional message input by user
    public void setMessage(String msg) {
        this.message = msg;
    }

    public String getMessage() {
        return message;
    }

    // Mark the transaction as completed
    public void completeTransaction() {
        this.status = TransactionStatus.COMPLETED; // update state
    }

    // Mark the transaction as failed (e.g., insufficient balance)
    public void failTransaction() {
        this.status = TransactionStatus.FAILED;
    }

    // Mark the transaction as reversed (undo)
    public void reverseTransaction() {
        this.status = TransactionStatus.REVERSED;
    }

    // Print transaction info (good for testing)
    @Override
    public String toString() {
        return "Transaction{" +
                "transactionId='" + transactionId + '\'' +
                ", senderId='" + senderId + '\'' +
                ", receiverId='" + receiverId + '\'' +
                ", amount=" + amount +
                ", type=" + type +
                ", status=" + status +
                ", timestamp=" + timestamp +
                '}';
    }

    // Different kinds of transactions(if time allowed we can use all the type and status)
    public enum TransactionType {
        PAYMENT, REFUND, DEPOSIT, WITHDRAWAL, FRAUD
    }

    // Different statuses a transaction can be in
    public enum TransactionStatus {
        PENDING, COMPLETED, FAILED, REVERSED, REVIEW_REQUIRED, APPROVED, REJECTED
    }
}
