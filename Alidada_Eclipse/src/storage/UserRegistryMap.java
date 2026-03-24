package storage;

import java.util.HashMap;
import model.User;

public class UserRegistryMap implements UserRegistryADT {

   private HashMap<String, User> userMap = new HashMap<>();
   
   public UserRegistryMap() {
       this.userMap = new HashMap<>();
   }

   @Override
   public boolean registerUser(User user) {
       if (user == null || userMap.containsKey(user.getUserId())) {
           return false; 
       }
       userMap.put(user.getUserId(), user);
       return true;
   }

   @Override
   public User getUser(String userId) {
       return userMap.get(userId);
   }

   @Override
   public boolean userExists(String userId) {
       return userMap.containsKey(userId);
   }

   @Override
   public void removeUser(String userId) {
       userMap.remove(userId);
   }

   @Override
   public int getUserCount() {
       return userMap.size();
   }

   @Override
   public Iterable<User> getAllUsers() { // can see all user
	    return userMap.values();
   }

   @Override
   public User getUserByEmail(String email) {
	    if (email == null) return null;

	    for (User u : userMap.values()) {
	        if (u.getEmail().equalsIgnoreCase(email)) {
	            return u;
	        }
	    }
	    return null;
   }

   @Override
   public boolean authenticate(String userId, String password) {
       User user = userMap.get(userId);
       if (user != null) {
           return user.checkPassword(password);
       }
       return false;
   }

   @Override
   public boolean deposit(String userId, double amount) {
       User u = userMap.get(userId);
       if (u != null && amount > 0) {
           u.addBalance(amount);
           return true;
       }
       return false;
   }

   @Override
   public boolean pay(String senderId, String receiverId, double amount) { 
	    User sender = userMap.get(senderId);
	    User receiver = userMap.get(receiverId);

	    if (sender != null && receiver != null && amount > 0) { 
	        if (sender.deductBalance(amount)) { 
	            receiver.addBalance(amount); 
	            return true;
	        }
	    }
	    return false;
   }

   @Override
   public boolean withdraw(String userId, double amount) {
	    User u = userMap.get(userId);
	    if (u != null && amount > 0) { 
	        return u.deductBalance(amount);
	    }
	    return false;
   }

   @Override
   public boolean refund(String userId, double amount) { 
	    User u = userMap.get(userId);
	    if (u != null && amount > 0) {
	        u.addBalance(amount);
	        return true;
	    }
	    return false;
   }

   @Override
   public boolean reportFraud(String userId, String message) { 
	    User u = userMap.get(userId);
	    if (u != null) {
	        System.out.println("[FRAUD REPORT] User " + userId + ": " + message);
	        return true;
	    }
	    return false;
   }

   @Override
   public boolean resetPassword(String userId, String newPassword) {
	    User user = userMap.get(userId);
	    if (user != null) {
	        user.setPassword(newPassword); 
	        return true;
	    }
	    return false;
   }
}
