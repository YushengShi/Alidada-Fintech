//mine
package storage;

import model.Item;
import model.Transaction;
import model.User;
import queue.TransactionQueue;
import service.PaymentService;
import stack.TransactionHistory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Stack;

public class AppState {

    private static UserRegistryADT userRegistry;          
    private static TransactionQueue transactionQueue;
    private static PaymentService paymentService;
    private static TransactionHistory transactionHistory;   // NEW

    // Recommended Items 
    private static List<Item> cachedRecommendedItems;
    private static final Set<String> favoriteItemIds = new HashSet<>();
    // Stack for undo remove in Recommended
    private static final Stack<Item> dismissedItems = new Stack<>();

    // Manage all transactions 
    private static final List<Transaction> allTransactions = new ArrayList<>();
    private static final Map<String, List<Transaction>> userTransactions = new HashMap<>();

    // current user
    private static User currentUser;

    public static void initialize() {
        userRegistry = new UserRegistryMap();                        
        transactionQueue = new TransactionQueue();
        paymentService = new PaymentService(userRegistry, transactionQueue);
        transactionHistory = new TransactionHistory();  // NEW
    }

    // ================== Core getters ==================
    public static UserRegistryADT getUserRegistry() {             
        return userRegistry;
    }

    public static TransactionQueue getTransactionQueue() {
        return transactionQueue;
    }

    public static PaymentService getPaymentService() {
        return paymentService;
    }

    public static TransactionHistory getTransactionHistory() {  // NEW
        return transactionHistory;
    }


    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    // Transaction history
    public static void addTransaction(Transaction t) {
        if (t == null) return;

        allTransactions.add(t);

        // sender
        userTransactions
                .computeIfAbsent(t.getSenderId(), k -> new ArrayList<>())
                .add(t);

        // receiver
        userTransactions
                .computeIfAbsent(t.getReceiverId(), k -> new ArrayList<>())
                .add(t);
    }

    public static List<Transaction> getUserTransactions(String userId) {
        if (userId == null) return Collections.emptyList();
        return userTransactions.getOrDefault(userId, Collections.emptyList());
    }

    // Recommended Items Section
    public static List<Item> getRecommendedItemsForCurrentUser() {
        if (cachedRecommendedItems == null) {
            cachedRecommendedItems = ItemRepository.getRandomItems(6);
        }
        return cachedRecommendedItems;
    }

    public static void removeRecommendedItem(Item item) {
        if (cachedRecommendedItems != null && item != null) {
            cachedRecommendedItems.remove(item);
        }
    }

    public static void addRecommendedItem(Item item) {
        if (cachedRecommendedItems != null && item != null &&
                !cachedRecommendedItems.contains(item)) {
            cachedRecommendedItems.add(item);
        }
    }

    // favorites (if not already present)
    public static boolean isFavoriteItem(String itemId) {
        return favoriteItemIds.contains(itemId);
    }

    public static void addFavoriteItem(String itemId) {
        if (itemId != null) {
            favoriteItemIds.add(itemId);
        }
    }

    public static void removeFavoriteItem(String itemId) {
        if (itemId != null) {
            favoriteItemIds.remove(itemId);
        }
    }

    // stack support for undo remove
    public static void pushDismissedItem(Item item) {
        if (item != null) {
            dismissedItems.push(item);
        }
    }

    public static Item popLastDismissedItem() {
        if (dismissedItems.isEmpty()) return null;
        return dismissedItems.pop();
    }

    public static boolean hasDismissedItems() {
        return !dismissedItems.isEmpty();
    }
}
