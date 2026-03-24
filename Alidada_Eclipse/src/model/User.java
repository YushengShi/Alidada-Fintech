package model;

import java.util.Objects;

public class User {

    // unique id of a user（use at login, transfer, search)
    private String userId;

    // display name of the user, mainly for UI showing
    private String name;

    // user’s email, used for login or searching someone
    private String email;

    // password storage
    private String password;

    // the user’s balance 
    private double balance;

    // role of the user, either "admin" or "user" this is here because we initially wanted to implement an admin role, but due to time constraints, we didn't complete it.
    private String role;


    // constructor used when we create a new user object
    public User(String userId, String name, String email,
                String password, double balance, String role) {

        // assigning all values (basic initialization)
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.password = password;

        // initial balance amount
        this.balance = balance;

        // store the role (admin/user)
        this.role = role;
    }


    // getter methods below, basically allow other parts of program to read properties

    public String getUserId() { 
        return userId; 
    }

    public String getName() { 
        return name; 
    }

    public String getEmail() { 
        return email; 
    }

    public double getBalance() { 
        return balance; 
    }

    // return user’s role
    public String getRole() {
        return role;
    }


    // add money to balance (like deposit or receiving transfer)
    public void addBalance(double amount) {
        // only positive amount allowed
        if (amount > 0) {
            balance += amount;
        }
    }

    // deduct money from balance (like sending money)
    public boolean deductBalance(double amount) {
        // must be positive AND user must have enough funds
        if (amount > 0 && balance >= amount) {
            balance -= amount;  // money reduced
            return true;        // success
        }
        return false;           // not enough money or invalid amount
    }

    // check if input password matches this user’s password
    public boolean checkPassword(String input) {
        return Objects.equals(this.password, input);
    }


    // override equals so that two users are considered the same because userId should be unique
    @Override
    public boolean equals(Object o) {

        if (this == o) return true; // same object, no need to check

        if (o == null || getClass() != o.getClass()) return false; 
        // means: if o is null OR o is not User, return false

        User user = (User) o;

        // main comparison: compare userId
        return Objects.equals(userId, user.userId);
    }

    @Override
    public int hashCode() {
        // hash based on userId (important for hash-based collections)
        return Objects.hash(userId);
    }


    // convert user object to readable string (mainly debug purpose)
    @Override
    public String toString() {
        return "User{" +
                "userId='" + userId + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", balance=" + balance +
                ", role='" + role + '\'' +
                '}';
    }


    // setter methods below (changing existing values)

    public void setPassword(String password) {
        this.password = password;
    }

    // this returns full name directly
    public String getFullName() {
        return name;
    }

    // allow email to be changed
    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

}
