/*package storage;

import java.util.HashMap;
import model.User;

public class UserRegistry {

   private HashMap<String, User> userMap = new HashMap<>();
   
   public UserRegistry() {
       this.userMap = new HashMap<>();
   }

   public boolean registerUser(User user) {
       if (user == null || userMap.containsKey(user.getUserId())) {
           return false; 
       }
       userMap.put(user.getUserId(), user);
       return true;
   }

 
   public User getUser(String userId) {
       return userMap.get(userId);
   }
   public boolean userExists(String userId) {
       return userMap.containsKey(userId);
   }
   public void removeUser(String userId) {
       userMap.remove(userId);
   }
   public int getUserCount() {
       return userMap.size();
   }
   public Iterable<User> getAllUsers() { //admin can see all user
	    return userMap.values();
	}
   public User getUserByEmail(String email) {
	    if (email == null) return null;

	    for (User u : userMap.values()) {
	        if (u.getEmail().equalsIgnoreCase(email)) {
	            return u;
	        }
	    }
	    return null;
   }


   
   public boolean authenticate(String userId, String password) {
       User user = userMap.get(userId);
       if (user != null) {
           return user.checkPassword(password);
       }
       return false;
   }
   public boolean deposit(String userId, double amount) {
       User u = userMap.get(userId);
       if (u != null && amount > 0) {
           u.addBalance(amount);
           return true;
       }
       return false;
   }
   public boolean pay(String senderId, String receiverId, double amount) { //update now there is sender and receiver
	    User sender = userMap.get(senderId);
	    User receiver = userMap.get(receiverId);

	    if (sender != null && receiver != null && amount > 0) { //check to see if both user have sufficient money
	        if (sender.deductBalance(amount)) { //dedcut value
	            receiver.addBalance(amount); // add value
	            return true;
	        }
	    }
	    return false;
	}
   public boolean withdraw(String userId, double amount) {
	    User u = userMap.get(userId);
	    if (u != null && amount > 0) { //if user have sufficient money thy can withdraw from their account(we can add the checker later so that they can't overdrawn the account.
	        return u.deductBalance(amount);
	    }
	    return false;
	}
   public boolean refund(String userId, double amount) { //basic version of refund, return money to user, source doesnt matter
	    User u = userMap.get(userId);
	    if (u != null && amount > 0) {
	        u.addBalance(amount);
	        return true;
	    }
	    return false;
	}
   public boolean reportFraud(String userId, String message) { 
	    User u = userMap.get(userId);
	    if (u != null) {
	        System.out.println("[FRAUD REPORT] User " + userId + ": " + message);
	        return true;
	    }
	    return false;
	}




   public boolean resetPassword(String userId, String newPassword) {
	    User user = userMap.get(userId);
	    if (user != null) {
	        user.setPassword(newPassword);  // 
	        return true;
	    }
	    return false;
	}

}
*/