package storage;

import model.Transaction;
import model.Transaction.TransactionType;
import model.Transaction.TransactionStatus;
import model.User;
import queue.TransactionQueue;

import java.time.LocalDateTime;
import java.util.*;

//Preload some demo users and random transactions

public class DataSeeder {

    private static final Random rand = new Random();

    // create a random date time in 2024 make demo transactions real
    private static LocalDateTime randomDateTime() {
        // date handling
        int year = 2024; //since 2025 is not yet finish
        int month = 1 + rand.nextInt(12);       // 1–12
        int day = 1 + rand.nextInt(25);         // keep simple so no Feb bug
        int hour = rand.nextInt(24);            // 0–23
        int minute = rand.nextInt(60);
        int second = rand.nextInt(60);

        return LocalDateTime.of(year, month, day, hour, minute, second);
    }

    // generate random amount 10–200, rounded to 2 decimals
    private static double randomAmount() {
        return Math.round((10 + rand.nextDouble() * 190) * 100.0) / 100.0;
    }

    public static void preload() {

        // using ADT interface for user registry
        UserRegistryADT registry = AppState.getUserRegistry();

        // all transaction records stored inside our own queue ADT
        TransactionQueue queue = AppState.getTransactionQueue();

        // add an admin user first mainly use for ui debug purpose since admin have no user data
        registry.registerUser(new User(
                "admin",
                "Admin User",
                "admin@northeastern.edu",
                "1234",
                5000, // to check if the balance shows right
                "admin"
        ));

        // list of demo userId + names 
        String[][] users = {
                {"liwei", "Wei Li"},
                {"zhangran", "Ran Zhang"},
                {"chenhao", "Hao Chen"},
                {"wangyue", "Yue Wang"},
                {"sunmei", "Mei Sun"},
                {"linfeng", "Feng Lin"},
                {"yujia", "Jia Yu"},
                {"xiaotao", "Tao Xiao"},
                {"chenqiyao", "Qiyao Chen"},
                {"caoyu", "Yu Cao"},
                {"shiyusheng", "Yusheng Shi"}
        };

        // loop and register each user where it give each user basic attribute
        for (String[] u : users) {
            registry.registerUser(new User(
                    u[0],       // userId
                    u[1],       // full name
                    u[1].toLowerCase().replace(" ", ".") + "@northeastern.edu", // fake school email
                    "1234",     // simple password for all
                    1000 + rand.nextInt(2000),    // balance between 1k–3k so UI doesn’t look empty
                    "user"
            ));
        }

        // for random sender/receiver selection
        List<String> userIds = new ArrayList<>();
        for (String[] u : users) userIds.add(u[0]);

        // generate random transactions
        for (int i = 0; i < 40; i++) {

            // pick sender randomly
            String sender = userIds.get(rand.nextInt(userIds.size()));

            // pick receiver randomly (not same as sender) this is important
            String receiver = userIds.get(rand.nextInt(userIds.size()));
            while (receiver.equals(sender)) {
                receiver = userIds.get(rand.nextInt(userIds.size()));
            }

            // random money amount
            double amount = randomAmount();

            // create demo transaction and push into queue
            // queue stores the transaction history in order (FIFO)
            queue.enqueue(new Transaction(
                    sender,
                    receiver,
                    amount,
                    TransactionType.PAYMENT,        // all demo ones are payment
                    TransactionStatus.COMPLETED,    // mark them done
                    randomDateTime()                // random timestamp for realism
            ));
        }

        System.out.println(">>> Demo users + Random transactions generated."); //for debug purpose to make sure the demo data had been loaded
    }
}
