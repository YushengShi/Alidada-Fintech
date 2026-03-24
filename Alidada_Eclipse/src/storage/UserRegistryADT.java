package storage;

import model.User;

public interface UserRegistryADT {

    boolean registerUser(User user);
    User getUser(String userId);
    boolean userExists(String userId);
    void removeUser(String userId);
    int getUserCount();
    Iterable<User> getAllUsers();
    User getUserByEmail(String email);

    boolean authenticate(String userId, String password);

    boolean deposit(String userId, double amount);
    boolean pay(String senderId, String receiverId, double amount);
    boolean withdraw(String userId, double amount);
    boolean refund(String userId, double amount);
    boolean reportFraud(String userId, String message);

    boolean resetPassword(String userId, String newPassword);
}
